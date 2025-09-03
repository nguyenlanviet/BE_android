//package com.manager.account.service;
//
//import com.manager.account.business.*;
//import com.manager.account.config.JwtTokenUtil;
//import com.manager.account.constant.ResponseCode;
//import com.manager.account.dao.*;
//import com.manager.account.dto.*;
//import com.manager.account.entity.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.math.BigInteger;
//import java.util.HashMap;
//import java.util.Map;
//
//
//@Service
//public class LoginService {
//    @Autowired
//    UserDetailsServiceBusiness userDetailsServiceBusiness;
//    @Autowired
//    private JwtTokenUtil jwtTokenUtil;
//    @Autowired
//    CheckPassword checkPassword;
////    @Autowired
////    UsersInfoDAO usersInfoDAO;
////    @Autowired
////    PermisstionDAO permisstionDAO;
//    @Autowired
//    UserDAO userDAO;
//
//    public BaseResponseDTO execute(LoginRequestDTO login) throws UsernameNotFoundException {
//        BaseResponseDTO response = new BaseResponseDTO();
//        Users userDetails = userDetailsServiceBusiness.getUser(login.getUsername());
//        if(null != userDetails) {
//            if(checkPassword.execute(userDetails.getPassword(), login.getPassword())){
////                BigInteger userId = userDetails.getId();
////                UsersInfo usersInfo = usersInfoDAO.getByUserId(userId);
////                userDetails.setUsersInfo(usersInfo);
////                userDetails.setPermisstions(permisstionDAO.getListByUserId(userDetails.getId()));
////                userDetails.setPaths(permisstionDAO.getPath(userDetails.getId()));
////                userDetails.setRoles(permisstionDAO.getRoleByUserId(userDetails.getId()));
////
//                Map<String, Object> claims = new HashMap<>();
//                claims.put("data", userDetails);
//                String token = jwtTokenUtil.generateToken(userDetails.getUsername(), claims);
//                response.setData(new LoginResponseDTO(token));
//            } else {
//                response = new BaseResponseDTO(ResponseCode.USER_INVALID, "User or password invalid");
//            }
//        }
//
//        return response;
//    }
//
//    public BaseResponseDTO register(RegisterRequestDTO registerRequest) throws UsernameNotFoundException {
//        BaseResponseDTO response = new BaseResponseDTO();
//         PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
//        String pass = passwordEncoder.encode(registerRequest.getPassword());
//        Users result = userDetailsServiceBusiness.register(
//                registerRequest.getUsername(),
//                pass,
//                registerRequest.getFull_name(),
//                registerRequest.getPhone_number(),
//                registerRequest.getEmail(),
//                registerRequest.getRole(),
//                registerRequest.getBirthday()
//                );
//        if (result == null) {
//            response = new BaseResponseDTO(ResponseCode.USER_INVALID_V2, "Registration failed");
//        } else {
//            Map<String, Object> claims = new HashMap<>();
//            claims.put("data", result);
//            String token = jwtTokenUtil.generateToken(result.getUsername(), claims);
//            response.setData(new LoginResponseDTO(token));
//
//            response.setMessage("Registered successfully");
//        }
//        return response;
//    }
//
//    public BaseResponseDTO getInfo(String username) throws UsernameNotFoundException {
//        BaseResponseDTO response = new BaseResponseDTO();
//        Users userDetails = userDetailsServiceBusiness.getUser(username);
//        if(null != userDetails) {
//            response.setData(userDetails);
//        } else {
//            response = new BaseResponseDTO(ResponseCode.USER_INVALID, "User is not exists");
//        }
//
//        return response;
//    }
//
//    public BaseResponseDTO changePassword(ChangePasswordRequestDTO requestDTO){
//        BaseResponseDTO response = new BaseResponseDTO();
//        Users userDetails = userDetailsServiceBusiness.getUser(requestDTO.getUsername());
//
//        if(checkPassword.execute(userDetails.getPassword(), requestDTO.getPassword())){
//            if (checkPassword.execute(userDetails.getPassword(), requestDTO.getNewPassword())){
//                response = new BaseResponseDTO(ResponseCode.PASS_USED, "Password has been used");
//            }else {
//                userDetails.setPassword(checkPassword.passwordEncoder(requestDTO.getNewPassword()));
//                userDAO.save(userDetails);
//            }
//        } else {
//            response = new BaseResponseDTO(ResponseCode.USER_INVALID, "User or password invalid");
//        }
//        return response;
//    }
//
//    public BaseResponseDTO resetPassword(ResetPasswordRequestDTO requestDTO) {
//        BaseResponseDTO response = new BaseResponseDTO();
//        Users userDetails = userDetailsServiceBusiness.getUser(requestDTO.getUsername());
//        if (null == userDetails){
//            response = new BaseResponseDTO(ResponseCode.USER_INVALID, "User invalid");
//        }else {
//            userDetails.setPassword(checkPassword.passwordEncoder(requestDTO.getNewPassword()));
//            userDAO.save(userDetails);
//        }
//        return response;
//    }
//
//    public BaseResponseDTO getUserByUsername(String username){
//        BaseResponseDTO response = new BaseResponseDTO();
//        Users userDetails = userDetailsServiceBusiness.getUser(username);
//        if(null != userDetails) {
//            response.setData(userDetails);
//        }
//        return response;
//    }
//
//    public BaseResponseDTO getUserByEmail(String email){
//        BaseResponseDTO response = new BaseResponseDTO();
//        Users userDetails = userDetailsServiceBusiness.getUser(email);
//        if(null != userDetails) {
//            response.setCode("1");
//            response.setMessage("Email này đã tồn tại!");
//        }
//        return response;
//    }
//}
