package com.sit.common.models;

import java.util.List;

public class ApiResponse <T> {
	
	private String status;
	private String message;
	private T data;
	private List<T> dataList;
	
	public ApiResponse() { }

	public ApiResponse(String status, String message) {
		this.status = status;
		this.message = message;
	}

	public ApiResponse(String status, String message, T data) {
		this.status = status;
		this.message = message;
		this.data = data;
	}

	public ApiResponse(String status, String message, List<T> dataList) {
		this.status = status;
		this.message = message;
		this.dataList = dataList;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public List<T> getDataList() {
		return dataList;
	}

	public void setDataList(List<T> dataList) {
		this.dataList = dataList;
	}
	
}
