package com.typebot.ApiResponse;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class ApiResponseTemplete {
	
	

	public ResponseEntity<ApiResponse>apires(Object user,int status,boolean success){
		ApiResponse apiResponse=new ApiResponse();
		apiResponse.setData(user);
		apiResponse.setStatus(status);
		apiResponse.setSuccess(success);
		return new ResponseEntity<>(apiResponse,HttpStatus.valueOf(status));
		
	}
	
	public ResponseEntity<ApiResponse>apiresponse(Object user,int status,boolean success,String message){
		ApiResponse apiResponse=new ApiResponse();
		apiResponse.setData(user);
		apiResponse.setStatus(status);
		apiResponse.setSuccess(success);
		apiResponse.setMessage(message);
		return new ResponseEntity<>(apiResponse,HttpStatus.valueOf(status));
	}
	
	
}
