package com.example.userswithrolesservice.services;

import com.example.userswithrolesservice.boundaries.NewUserBoundary;
import com.example.userswithrolesservice.boundaries.UpdateUserBoundary;
import com.example.userswithrolesservice.boundaries.UserBoundary;

import java.util.List;

public interface UserService {

    UserBoundary createUser(NewUserBoundary newUser);

    void updateUser(String email, String password, UpdateUserBoundary updateUser);

    UserBoundary getUserByEmailAndPassword(String email, String password);

    List<UserBoundary> getAllUsers(int page, int size);

    List<UserBoundary> getUsersByEmailDomain(String domain, int page, int size);

    List<UserBoundary> getUsersByRole(String role, int page, int size);

    List<UserBoundary> getUsersByRegistrationToday(int page, int size);

    void deleteAllUsers();
}
