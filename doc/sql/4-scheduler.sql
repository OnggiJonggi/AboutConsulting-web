-- =============================================================================
-- AboutConsulting DBMS_SCHEDULER 등록 스크립트
-- [사전 권한] ABOUTCONSULTING 계정에 CREATE JOB 권한 필요 (GRANT CREATE JOB TO ABOUTCONSULTING;)
-- =============================================================================

-- 1. 장시간 미완료(READY) 비동기 분석 작업 실패 전환 잡 (매일 00:00 실행)
BEGIN
  DBMS_SCHEDULER.CREATE_JOB(
    job_name        => 'JOB_TIMEOUT_ANALYSIS',
    job_type        => 'STORED_PROCEDURE',
    job_action      => 'PROC_TIMEOUT_ANALYSIS',
    start_date      => TRUNC(SYSDATE + 1),
    repeat_interval => 'FREQ=DAILY; BYHOUR=0; BYMINUTE=0; BYSECOND=0',
    enabled         => TRUE,
    comments        => '24시간 이상 READY 상태인 생기부/모의고사 분석 작업 FAILED 전환'
  );
END;
/

-- 2. 분석 실패 파일 및 매핑 누락 고아 파일 정리 잡 (매일 00:10 실행)
BEGIN
  DBMS_SCHEDULER.CREATE_JOB(
    job_name        => 'JOB_CLEAN_ORPHAN_FILE',
    job_type        => 'STORED_PROCEDURE',
    job_action      => 'PROC_CLEAN_ORPHAN_FILE',
    start_date      => TRUNC(SYSDATE + 1) + INTERVAL '10' MINUTE,
    repeat_interval => 'FREQ=DAILY; BYHOUR=0; BYMINUTE=10; BYSECOND=0',
    enabled         => TRUE,
    comments        => '분석 실패(FAILED) 파일 및 매핑 누락 고아 파일 이력 기록 후 FILE_INFO 삭제'
  );
END;
/
