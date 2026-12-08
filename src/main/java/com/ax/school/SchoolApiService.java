package com.ax.school;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchoolApiService {
	private final RestTemplate restTemplate;
//	private final HmacComponent hmacComponent;

	@Value("${neis-data.key}")
	private String niesKeyStr;
	
	@Value("${public-data.key}")
	private String publicKeyStr;

	/**
	 * 나이스 교육정보포털 초/중/고 학교 데이터
	 * https://open.neis.go.kr/portal/data/service/selectServicePage.do
	 * 
	 * 초/중/고 모두 검색되는 제약이 있으나 고등학교만 필터링하면서 필요한 필드를 제공하는 API가 없음
	 * 학교명 접미사('~고', '~초', '~중') 기준 필터링은 예외 케이스가 존재하며,
	 * 추후 중학교 서비스 확장 가능성을 고려하여 전체 조회 결과를 그대로 사용
	 */
	public List<SchoolVO.Detail> getSchool(String schoolName) throws Exception {

		// 학교명 UTF-8로 인코딩하고 url에 삽입
		String urlStr = "https://open.neis.go.kr/hub/schoolInfo"
				+ "?KEY=" + niesKeyStr
				+ "&Type=json&pIndex=1&pSize=5"
				+ "&SCHUL_NM=" + URLEncoder.encode(schoolName, StandardCharsets.UTF_8);
		
		// 인코딩된 문자열로 uri만들기
		// 인코딩 안 된 문자열을 인코딩해 만드려면 new URI()사용
		URI uri = URI.create(urlStr);
		
		// 헤더 생성
		HttpHeaders headers = new HttpHeaders();
		headers.setAccept(List.of(MediaType.ALL));
		HttpEntity<Void> httpEntity = new HttpEntity<>(headers);

		// 요청
		ResponseEntity<SchoolApiVO.NiesWrapper1> response = 
				restTemplate.exchange(uri, HttpMethod.GET, httpEntity,
				SchoolApiVO.NiesWrapper1.class);
		
		SchoolApiVO.NiesWrapper1 body = response.getBody();
		
		// 파싱, Detail로 옮기기
		List<SchoolVO.Detail> result = new ArrayList<>();
		if (body != null && body.getData() != null) {
			for (SchoolApiVO.NiesBlock school : body.getData()) {
				result.add(SchoolVO.Detail.from(school));
			}
		}
		
		return result;
	}

	/**
	 * (미사용)
	 * 공공데이터 전국대학별학과정보표준데이터
	 * 
	 * 대학교와 개설 학과를 동시에 조회하기 위해 검토한 API이나,
	 * 검색어가 정확히 일치해야만 조회(부분 일치 미지원)되는 제약으로 인해 미사용 처리
	 */
//	public List<SchoolVO.UnivDetail> getUniv(String univ, String major) throws Exception {
//
//		// 잘못된 파라미터
//		if(univ==null || univ.equals("") || major==null || major.equals(""))
//			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
//		
//		
//		// 학교명 UTF-8로 인코딩하고 url에 삽입
//		String urlStr = "https://api.data.go.kr/openapi/tn_pubr_public_univ_major_api"
//				+ "?serviceKey=" + publicKeyStr
//				+ "&Type=json&pageNo=1&numOfRows=5"
//				+ "&SCHL_NM=" + URLEncoder.encode(univ, StandardCharsets.UTF_8)
//				+ "&SCHL_SE_NM=" + URLEncoder.encode("대학교", StandardCharsets.UTF_8)
//				+ "&SCSBJT_NM=" + URLEncoder.encode(major, StandardCharsets.UTF_8);
//		
//		// 인코딩된 문자열로 uri만들기
//		// 인코딩 안 된 문자열을 인코딩해 만드려면 new URI()사용
//		URI uri = URI.create(urlStr);
//		
//		// 헤더 생성
//		HttpHeaders headers = new HttpHeaders();
//		headers.setAccept(List.of(MediaType.ALL));
//		HttpEntity<Void> httpEntity = new HttpEntity<>(headers);
//
//		// 요청
//	    RestTemplate restTemplate = new RestTemplate();
//	    ResponseEntity<String> response = restTemplate.exchange(
//	            uri, HttpMethod.GET, httpEntity, String.class);
//
//	    if (response.getHeaders().getContentType().isCompatibleWith(MediaType.APPLICATION_XML)) {
//	    	/* 
//	    	 * 오류 발생 시 JSON이 아닌 XML 형식으로 응답됨
//	    	 * 별도 XML 파싱 대신 MIME 타입이 XML인 경우 404 예외로 처리
//	    	 */
//	        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
//	    }
//	    
//	    
//	    
//	    
//	    // 파싱
//	    ObjectMapper mapper = new ObjectMapper();
//	    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//
//	    SchoolApiVO.OpenDataWrapper apiResponse = mapper.readValue(
//	            response.getBody(), SchoolApiVO.OpenDataWrapper.class);
//
//	    // 폐과 제외
//	    List<SchoolVO.UnivDetail> result = apiResponse.getItems().stream()
//	            .filter(item -> !"폐과".equals(item.getMajorStatus()))
//	            .collect(Collectors.toList());
//	    
//	    // 대학+학과 HMAC해싱
//	    for(SchoolVO.UnivDetail univDetail : result) {
//	    	String univMajor = univDetail.getUniv()+univDetail.getMajor();
//	    	univDetail.setHmac(hmacComponent.hashing(univMajor));
//	    }
//	    
//	    return result;
//	}

}
