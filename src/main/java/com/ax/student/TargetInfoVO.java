package com.ax.student;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

public class TargetInfoVO {
	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	public static class Insert{
		@NotBlank(message="목표 대학을 입력해 주세요")
		@Pattern(regexp = StudentRegexp.TARGET_UNIV_REGEXP, message="목표 대학 이름 형식이 올바르지 않습니다")
		private String univ;
		
		@NotBlank(message="목표 전공을 입력해 주세요")
		@Pattern(regexp = StudentRegexp.TARGET_MAJOR_REGEXP, message="목표 전공 형식이 올바르지 않습니다")
		private String major;
		
		@Min(value = 1, message = "지망 순위는 1 이상 3 이하이어야 합니다")
		@Max(value = 3, message = "지망 순위는 1 이상 3 이하이어야 합니다")
		private int ranking;
		
		private String hmac; // 유효성 검사용 hmac(미사용)
	}
	
	@AllArgsConstructor
	@Getter
	@ToString
	public static class Pair{
		private String univ;
		private String major;
		private int ranking;
	}
}
