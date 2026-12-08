package com.ax.global.common;

import lombok.ToString;

/**
 * 페이징이 필요한 검색 요청시 사용하는 VO
 * 검색 VO에서 상속하여 사용
 */
@ToString
public class SearchPageVO {
    private int page = 1;
    // int startRow; - getter만 존재
    // int endRow; - getter만 존재
    
    
    public int getPage() {
		return page;
	}
	public void setPage(int page) {
		// 1페이지 미만이면 1페이지로 바꿔줌
	    this.page = (page < 1) ? 1 : page;
	    
	    // 1000페이지 초과하면 1000페이지로 바꿈
	    this.page = (page > PagingConstant.MAX_PAGE_SIZE) ? PagingConstant.MAX_PAGE_SIZE : page;
	}

    /**
     * startRow 검색 데이터 시작행
     * endRow 끝행
     * 계산 필드는 필드 없이 getter/setter만 작성해요
     */
    public int getStartRow() {
        return (page - 1) * PagingConstant.PAGE_SIZE + 1;
    }
    public int getEndRow() {
        return page * PagingConstant.PAGE_SIZE;
    }
}
