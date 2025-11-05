//package com.typebot.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.web.bind.annotation.CrossOrigin;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.typebot.dto.LoginRequest;
//import com.typebot.dto.LoginResponse;
//import com.typebot.dto.RegisterRequest;
//import com.typebot.model.User;
//import com.typebot.repository.UserRepository;
//import com.typebot.security.JwtUtilis;
//import jakarta.validation.Valid;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@RestController
//@RequestMapping("/api/v1/Auth")
//@CrossOrigin(origins = "*")
//public class AuthController {
//	@Autowired
//	UserRepository userDao;
////	@Autowired
////    AuthenticationManager authenticationManager;
//	@Autowired
//	private PasswordEncoder passwordEncoder;
//
//	
//  @Autowired
//  JwtUtilis utils;
//  
//	@GetMapping("/working")
//	public String get() {
//		return "hello";
//	}
//	
//	
//	   @PostMapping("/login")
//	    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
//
////	        Authentication authentication = authenticationManager.authenticate(
////	                new UsernamePasswordAuthenticationToken(
////	                        loginRequest.getEmail(),
////	                        loginRequest.getPassword()
////	                )
////	        );
//
//	        // 2️⃣ Get authenticated user details
//	        User user = userDao.findByEmail(loginRequest.getEmail());
//	        if (user == null) {
//	            return ResponseEntity.status(401).build();
//	        }
//
//	        // 3️⃣ Generate JWT using JwtUtilis
//	        String token = utils.generateJwt(user.getEmail()); // pass email or username
//
//	        // 4️⃣ Build response
//	        LoginResponse response = LoginResponse.builder()
//	                .token(token)
//	                .email(user.getEmail())
//	                .name(user.getName())
//	                .build();
//
//	        return ResponseEntity.ok(response);
//	    }
//
//	   @PostMapping("/register")
//	   public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest request) throws Exception {
//	       if (userDao.existsByEmail(request.getEmail())) {
////	           return ResponseEntity.badRequest().body("Email already exists");
//	    	   throw new Exception("Email already exists");
//	       }
//
//	       User user = new User();
//	       user.setEmail(request.getEmail());
//	       user.setName(request.getName());
////	       user.setPassword(passwordEncoder.encode(request.getPassword())); 
//	       user.setPassword(request.getPassword());
//
//	       userDao.save(user);
//
//	       return ResponseEntity.ok(user);
//	   }
//
//}
