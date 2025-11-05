package com.typebot.Interceptor;





import org.apache.logging.slf4j.SLF4JProvider;

//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;


import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import jakarta.servlet.http.HttpServletResponse;



//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;

//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;

//
////
@SuppressWarnings({ "deprecation"})
@Component
public class Interceptor implements HandlerInterceptor {
@Autowired
//SLF4JProvider jwtUtils;
//	baseerror Baseerror;
	

	
	public static final String Authorization = "Authorization";
	@SuppressWarnings({ "static-access", "unused"})
	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object object) throws Exception {
		System.out.println("its pass in interceptor");
		request.getSession().setMaxInactiveInterval(3);
		String authorization = null;
		System.out.println("interceptor kulla varuthu");
	    authorization= validateHeader(request.getHeader(Authorization));
	   
//	     String cl=jwtUtils.verify(authorization);
//	   if (cl.equals("401")) {
//		response.setStatus(401);
//		return false;
//	    }
	   
	   
		response.addHeader(Authorization,authorization);
		return true;
	}
	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			ModelAndView modelAndView) 
					throws Exception {
//		super.postHandle(request, response, handler, modelAndView);
	}
	
	private String validateHeader(String header){
	
	   if (header != null && !"".equals(header.trim()) && !header.matches("^([a-zA-Z_$][a-zA-Z\\d_\\d-\\d\\s.$]*)$")){ 
		   throw new IllegalArgumentException(); 
	   }
	   return header;
	}

	@SuppressWarnings("unused")
	private String validateURL(String url){
	   if (url != null && !"".equals(url.trim()) && !url.matches("^((((https?)://))(%[0-9A-Fa-f]{2}|[-()_.!~*';/?:@&=+$,A-Za-z0-9])+)([).!';/?:,][[:blank:]])?$")){ 
		   throw new IllegalArgumentException(); 
	   }
	   return url;
	}
}	


