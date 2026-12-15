-- =============================================================================
-- AboutConsulting 비동기 분석 타임아웃 및 고아/실패 파일 메타데이터 정리 프로시저
--
-- [참고]
--   1. AboutConsulting의 현재 스키마(FILE_INFO)에는 STATUS, EXPIRE_ON 컬럼이 없으며,
--      FILE_HISTORY / RECORD_FILE / MOCK_FILE FK에 ON DELETE 옵션이 선언되어 있지 않으므로
--      참조 정리(FILE_HISTORY.FILE_NO = NULL, RECORD_FILE/MOCK_FILE 삭제) 후 FILE_INFO를 삭제한다.
--   2. Oracle DB 프로시저는 AWS S3 버킷 객체를 직접 삭제할 수 없으므로,
--      본 프로시저는 실패·고아 파일의 메타데이터를 FILE_INFO에서 삭제하고
--      FILE_HISTORY에 DELETED 이력을 남기는 역할까지 담당한다.
--      실제 S3 고아 파일 물리 삭제는 FILE_HISTORY(FILE_NO IS NULL, ACTION = 'DELETED')의
--      SAVE_PATH / CHANGED_NAME을 기준으로 별도 백엔드 배치(AWS SDK deleteObject)에서 수행한다.
-- =============================================================================


-- -----------------------------------------------------------------------------
-- 1. PROC_TIMEOUT_ANALYSIS
--    서버 재시작·장애 등으로 READY 상태에서 24시간 이상 멈춰 있는
--    생기부(RECORD_ANALYSIS_GROUP) 및 모의고사(MOCK_GROUP) 분석 작업을 FAILED로 전환
-- -----------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE PROC_TIMEOUT_ANALYSIS AS
BEGIN
  -- 장시간 미완료 생기부 분석 작업 실패 처리
  UPDATE RECORD_ANALYSIS_GROUP
  SET STATUS = 'FAILED',
      COMPLETED_AT = SYSDATE
  WHERE STATUS = 'READY'
    AND STARTED_AT <= SYSDATE - 1;

  -- 장시간 미완료 모의고사 분석 작업 실패 처리
  UPDATE MOCK_GROUP
  SET STATUS = 'FAILED',
      COMPLETED_AT = SYSDATE
  WHERE STATUS = 'READY'
    AND STARTED_AT <= SYSDATE - 1;

  COMMIT;
EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    RAISE;
END PROC_TIMEOUT_ANALYSIS;
/


-- -----------------------------------------------------------------------------
-- 2. PROC_CLEAN_ORPHAN_FILE
--    아래 대상 파일의 메타데이터를 FILE_HISTORY에 DELETED 이력으로 기록한 뒤
--    FK 제약 순서에 맞추어 FILE_INFO에서 삭제
--      (1) 분석 실패(STATUS = 'FAILED')된 RECORD_ANALYSIS_GROUP에 연결된 파일
--      (2) 분석 실패(STATUS = 'FAILED')된 MOCK_GROUP에 연결된 파일
--      (3) 최초 등록(ACTION = 'ACTIVE') 후 24시간 이상 경과했으나
--          RECORD_FILE, MOCK_FILE 어느 쪽에도 매핑되지 않은 고아 파일
-- -----------------------------------------------------------------------------
CREATE OR REPLACE PROCEDURE PROC_CLEAN_ORPHAN_FILE AS
  TYPE t_file_no_tab IS TABLE OF FILE_INFO.FILE_NO%TYPE;
  v_file_nos t_file_no_tab;
BEGIN
  -- 정리 대상 FILE_NO 수집
  SELECT DISTINCT FI.FILE_NO
  BULK COLLECT INTO v_file_nos
  FROM FILE_INFO FI
  WHERE
    -- (1) 분석 실패한 생기부 그룹에 연결된 파일
    EXISTS (
      SELECT 1
      FROM RECORD_FILE RF
      INNER JOIN RECORD_ANALYSIS_GROUP RAG ON RAG.GROUP_NO = RF.GROUP_NO
      WHERE RF.FILE_NO = FI.FILE_NO
        AND RAG.STATUS = 'FAILED'
    )
    -- (2) 분석 실패한 모의고사 그룹에 연결된 파일
    OR EXISTS (
      SELECT 1
      FROM MOCK_FILE MF
      INNER JOIN MOCK_GROUP MG ON MG.GROUP_NO = MF.GROUP_NO
      WHERE MF.FILE_NO = FI.FILE_NO
        AND MG.STATUS = 'FAILED'
    )
    -- (3) 등록 후 1일 이상 경과했으나 어떤 매핑 테이블에도 속하지 않은 고아 파일
    OR (
      EXISTS (
        SELECT 1
        FROM FILE_HISTORY FH
        WHERE FH.FILE_NO = FI.FILE_NO
          AND FH.ACTION = 'ACTIVE'
          AND FH.ACTION_AT <= SYSDATE - 1
      )
      AND NOT EXISTS (
        SELECT 1
        FROM RECORD_FILE RF
        WHERE RF.FILE_NO = FI.FILE_NO
      )
      AND NOT EXISTS (
        SELECT 1
        FROM MOCK_FILE MF
        WHERE MF.FILE_NO = FI.FILE_NO
      )
    );

  IF v_file_nos.COUNT > 0 THEN
    -- 1) FILE_HISTORY에 삭제 이력(DELETED) 기록 (S3 정리 배치 대상 식별용)
    FORALL i IN 1 .. v_file_nos.COUNT
      INSERT INTO FILE_HISTORY (
        FILE_NO,
        ORIGINAL_NAME,
        CHANGED_NAME,
        SAVE_PATH,
        ACTION,
        ACTION_AT,
        ACTION_BY
      )
      SELECT
        NULL,
        FI.ORIGINAL_NAME,
        FI.CHANGED_NAME,
        FI.SAVE_PATH,
        'DELETED',
        SYSDATE,
        NULL
      FROM FILE_INFO FI
      WHERE FI.FILE_NO = v_file_nos(i);

    -- 2) 기존 FILE_HISTORY의 FK 참조 해제 (ON DELETE SET NULL 미선언 대응)
    FORALL i IN 1 .. v_file_nos.COUNT
      UPDATE FILE_HISTORY
      SET FILE_NO = NULL
      WHERE FILE_NO = v_file_nos(i);

    -- 3) 매핑 테이블(RECORD_FILE, MOCK_FILE) 참조 행 삭제 (ON DELETE CASCADE 미선언 대응)
    FORALL i IN 1 .. v_file_nos.COUNT
      DELETE FROM RECORD_FILE
      WHERE FILE_NO = v_file_nos(i);

    FORALL i IN 1 .. v_file_nos.COUNT
      DELETE FROM MOCK_FILE
      WHERE FILE_NO = v_file_nos(i);

    -- 4) FILE_INFO에서 메타데이터 삭제
    FORALL i IN 1 .. v_file_nos.COUNT
      DELETE FROM FILE_INFO
      WHERE FILE_NO = v_file_nos(i);
  END IF;

  COMMIT;
EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    RAISE;
END PROC_CLEAN_ORPHAN_FILE;
/
