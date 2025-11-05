package com.typebot.ApiResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;


public class ApiResponse {
	public Object data;
	public boolean success;
	public int status;
	public String message;
	public Object meta;
	
	
	public  ApiResponse() {
		this.status = HttpStatus.OK.value();
        this.success=true; 
	}


	public Object getData() {
		return data;
	}


	public void setData(Object data) {
		this.data = data;
	}


	public boolean isSuccess() {
		return success;
	}


	public void setSuccess(boolean success) {
		this.success = success;
	}


	public int getStatus() {
		return status;
	}


	public void setStatus(int status) {
		this.status = status;
	}


	public String getMessage() {
		return message;
	}


	public void setMessage(String message) {
		this.message = message;
	}


	public Object getMeta() {
		return meta;
	}


	public void setMeta(Object meta) {
		this.meta = meta;
	}
	
	
	

}
