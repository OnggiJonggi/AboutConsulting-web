package com.ax.member;

import java.util.List;

import com.ax.global.common.SearchPageVO;
import com.ax.global.security.role.RoleEnum;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

public class MemberVO {
	@NoArgsConstructor
	@AllArgsConstructor
	@Getter
	public static class Login{
		
		@NotBlank(message="아이디를 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.ID_REGEXP, message="아이디 형식이 올바르지 않습니다.")
		private String userId;
		
		@NotBlank(message="비밀번호를 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.PWD_REGEXP, message="비밀번호 형식이 올바르지 않습니다.")
		private String userPwd;
	}
	
	@NoArgsConstructor
	@AllArgsConstructor
	@Data
	@ToString
	public static class Detail {
		
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
		private int memberNo;
		
		private String encMemberNo;
		private String userId;
		
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
		private String userPwd;
		private String name;
		private String nickname;
		private String phone;
		private MemberStatusEnum status;
		
		private List<String> role;
	}
	
	@NoArgsConstructor
	@AllArgsConstructor
	@Data
	public static class Insert{
		private int memberNo;
		
		@NotBlank(message="아이디를 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.ID_REGEXP, message="아이디 형식이 올바르지 않습니다.")
		private String userId;
		
		@NotBlank(message="비밀번호를 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.PWD_REGEXP, message="비밀번호 형식이 올바르지 않습니다.")
		private String userPwd;
		
		@NotBlank(message="이름을 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.NAME_REGEXP, message="이름 형식이 올바르지 않습니다.")
		private String name;
		
		@NotBlank(message="별명을 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.NAME_REGEXP, message="별명 형식이 올바르지 않습니다.")
		private String nickname;
	}

	@NoArgsConstructor
	@AllArgsConstructor
	@Data
	@ToString(callSuper = true)
	@EqualsAndHashCode(callSuper = true)
	public static class Search extends SearchPageVO{
		private String userId;
		private String name;
		private String nickname;
		private String phone;
		private MemberStatusEnum status;
		private RoleEnum role;
	}
	
	
	@NoArgsConstructor
	@AllArgsConstructor
	@Data
	@ToString
	public static class Update{
		
		@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
		private int memberNo;
		
		private String encMemberNo;
		
		@Pattern(regexp = MemberRegexp.PWD_REGEXP, message="비밀번호 형식이 올바르지 않습니다.")
		private String userPwd;
		
		@NotBlank(message="이름을 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.NAME_REGEXP, message="이름 형식이 올바르지 않습니다.")
		private String name;
		
		@NotBlank(message="별명을 입력해 주세요.")
		@Pattern(regexp = MemberRegexp.NAME_REGEXP, message="별명 형식이 올바르지 않습니다.")
		private String nickname;
		
		@Pattern(regexp = MemberRegexp.PHONE_REGEXP, message="전화번호 형식이 올바르지 않습니다.")
		private String phone;
	}
}
