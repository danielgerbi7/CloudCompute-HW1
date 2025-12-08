package com.example.userswithrolesservice.controllers;

import com.example.userswithrolesservice.boundaries.NewUserBoundary;
import com.example.userswithrolesservice.boundaries.UpdateUserBoundary;
import com.example.userswithrolesservice.boundaries.UserBoundary;
import com.example.userswithrolesservice.services.UserService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public UserBoundary createUser(@RequestBody NewUserBoundary newUser) {
        return this.userService.createUser(newUser);
    }

    @PutMapping(
            path = "/{email}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public void updateUser(
            @PathVariable("email") String email,
            @RequestParam("password") String password,
            @RequestBody UpdateUserBoundary update) {

        this.userService.updateUser(email, password, update);
    }

    @GetMapping(
            path = "/{email}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public UserBoundary getUserByEmailAndPassword(
            @PathVariable("email") String email,
            @RequestParam("password") String password) {

        return this.userService.getUserByEmailAndPassword(email, password);
    }

    @GetMapping(
            params = {"page", "size", "!criteria", "!value"},
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public UserBoundary[] getAllUsers(
            @RequestParam("page") int page,
            @RequestParam("size") int size) {

        List<UserBoundary> users =
                this.userService.getAllUsers(page, size);

        return users.toArray(new UserBoundary[0]);
    }

    @GetMapping(
            params = {"criteria=byEmailDomain", "value", "page", "size"},
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public UserBoundary[] getUsersByEmailDomain(
            @RequestParam(name = "criteria",required = false) String criteria,
            @RequestParam(value = "value", required = false) String domain,
            @RequestParam("page") int page,
            @RequestParam("size") int size) {

        List<UserBoundary> users =
                this.userService.getUsersByEmailDomain(domain, page, size);

        return users.toArray(new UserBoundary[0]);
    }

    @GetMapping(
            params = {"criteria=byRole", "value", "page", "size"},
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public UserBoundary[] getUsersByRole(
            @RequestParam(name = "criteria",required = false) String criteria,
            @RequestParam(value = "value", required = false) String role,
            @RequestParam("page") int page,
            @RequestParam("size") int size) {

        List<UserBoundary> users =
                this.userService.getUsersByRole(role, page, size);

        return users.toArray(new UserBoundary[0]);
    }
    @GetMapping(
            params = {"criteria=byRegistrationToday", "page", "size"},
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public UserBoundary[] getUsersByRegistrationToday(
            @RequestParam(name = "criteria",required = false) String criteria,
            @RequestParam("page") int page,
            @RequestParam("size") int size) {

        List<UserBoundary> users =
                this.userService.getUsersByRegistrationToday(page, size);

        return users.toArray(new UserBoundary[0]);
    }

    @DeleteMapping
    public void deleteAllUsers() {
        this.userService.deleteAllUsers();
    }
}
