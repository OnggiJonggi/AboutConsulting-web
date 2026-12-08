package com.ax.school;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

public class SchoolVO {
	
	/**
	 * TODO : api검색을 하지 않고 삽입하는 객체
	 */
	@NoArgsConstructor
	@AllArgsConstructor
	@Data
	public static class Insert{
		
		@NotBlank(message="학교 코드를 입력해 주세요")
		private String schoolCode;
		
		@NotBlank(message="학교 이름을 입력해 주세요")
		@Pattern(regexp = SchoolRegexp.NAME_REGEXP, message="학교 이름 형식이 올바르지 않습니다")
		private String name;
		
		@NotBlank(message="시/도를 입력해 주세요")
		@Pattern(regexp = SchoolRegexp.PROVINCE_REGEXP, message="주소 형식이 올바르지 않습니다")
		private String sido;
		
		@Pattern(regexp = SchoolRegexp.PROVINCE_REGEXP, message="주소 형식이 올바르지 않습니다")
		private String sigungu;
		
		@Pattern(regexp = SchoolRegexp.COEDUCATION_REGEXP, message="남녀공학 여부 형식이 올바르지 않습니다")
		private String coeducation;
		
		@Pattern(regexp = SchoolRegexp.SPECIALIZED_REGEXP, message="특성화고 구분 형식이 올바르지 않습니다")
		private String specialized;
		
		@Pattern(regexp = SchoolRegexp.SPECIALIZED_TYPE_REGEXP, message="특성화고 계열 형식이 올바르지 않습니다")
		private String specializedType;
		
		
	}
	
	
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	@ToString
	@Builder
	public static class Detail{
		private String schoolCode;
		private String name;
		private String sido;
		private String sigungu;
		private String coeducation;
		private String specialized;
		private String specializedType;
		
		/**
		 * 공공데이터 api응답을
		 * Detail로 고쳐 쓰기
		 * 
		 * @param ApiSchoolVO.apiResponse
		 * @Return SchoolVO.Detail
		 */
		public static SchoolVO.Detail from(SchoolApiVO.NiesBlock response) {
			String coeducation;
			String sigungu = "";
			String specialized = "";
			String specializedType = "";
			
			// 주소
			if(response.getOrgRdnma()!=null) {
				String[] addresses = response.getOrgRdnma().split(" ");
				if (addresses.length > 1) {
					if (addresses[1].endsWith("시")
						|| addresses[1].endsWith("군")
						|| addresses[1].endsWith("구")) {
						sigungu = addresses[1];
					}
				}
			}
			
			// 남녀공학
		    if(response.getCoeduScNm() == null) {
		    	coeducation = "";
		    }else if(response.getCoeduScNm().equals("남여공학")) {
				coeducation = "공학";
			}else {
				coeducation = response.getCoeduScNm();
			}
			
			// 특성화고
		    if(response.getHsScNm() != null) {
			    if(response.getHsScNm().equals("자율고")
					|| response.getHsScNm().equals("특성화고")
					|| response.getHsScNm().equals("특목고")
					) {
					specialized = response.getHsScNm();
				}
		    }
		    
		    // 특성화고 구분명
		    if(response.getSpclyPurpsHsOrdNm()!=null
							&& !response.getSpclyPurpsHsOrdNm().isEmpty()) {
		    	specializedType = response.getSpclyPurpsHsOrdNm();
		    }
			
			return SchoolVO.Detail.builder()
					.schoolCode(response.getSdSchulCode())
					.name(response.getSchulNm())
					.sido(response.getLctnScNm())
					.sigungu(sigungu)
					.coeducation(coeducation)
					.specialized(specialized)
					.specializedType(specializedType)
					.build();
		}
	}
	
	@AllArgsConstructor
	@NoArgsConstructor
	@Getter
	@ToString
	public static class UnivDetail{
		
		@JsonProperty("SCHL_NM")
		private String univ;
		
		@JsonProperty("SCSBJT_NM")
		private String major;
		
		@JsonProperty("SCSBJT_STTS_NM")
		private String majorStatus; // 학과 상태명
		
		@JsonProperty("UNIV_ONESLF_AFIL_NM")
		private String department; // 학과 계열명
		
		private String hmac; // 유효성 검사용 hmac

		
		
		public void setHmac(String hmac) {
			this.hmac = hmac;
		}
	}
}
