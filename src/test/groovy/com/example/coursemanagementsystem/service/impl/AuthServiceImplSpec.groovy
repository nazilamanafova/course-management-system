package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.requestDto.LoginRequest
import com.example.coursemanagementsystem.dto.requestDto.RegisterRequest
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.Role
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.DuplicateResourceException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.repository.UserRepository
import com.example.coursemanagementsystem.security.JwtService
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.crypto.password.PasswordEncoder
import spock.lang.Specification
import spock.lang.Subject

class AuthServiceImplSpec extends Specification{
    UserRepository userRepository = Mock()
    PasswordEncoder passwordEncoder = Mock()
    JwtService jwtService = Mock()

    @Subject
    AuthServiceImpl authService = new AuthServiceImpl(
            userRepository,
            passwordEncoder,
            jwtService
    )

    def "should register new student and return auth response"() {
        given:
        def request = new RegisterRequest(fullName: "Ali Veliyev", email: "ali@test.com", password: "password123")
        def savedUser = new UserEntity(id: 1L, fullName: "Ali Veliyev", email: "ali@test.com", password: "encodedPassword", role: Role.STUDENT)

        userRepository.existsByEmail("ali@test.com") >> false
        passwordEncoder.encode("password123") >> "encodedPassword"
        userRepository.save(_ as UserEntity) >> savedUser
        jwtService.generateToken(savedUser) >> "jwt-token"

        when:
        def result = authService.register(request)

        then:
        result.token == "jwt-token"
        result.email == "ali@test.com"
        result.role == Role.STUDENT
    }

    def "should throw DuplicateResourceException when email is already registered"() {
        given:
        def request = new RegisterRequest(email: "ali@test.com")
        userRepository.existsByEmail("ali@test.com") >> true

        when:
        authService.register(request)

        then:
        def ex = thrown(DuplicateResourceException)
        ex.message == "Email already registered"
        0 * userRepository.save(_)
    }

    def "should login successfully when credentials are valid"() {
        given:
        def request = new LoginRequest(email: "ali@test.com", password: "password123")
        def user = new UserEntity(id: 1L, email: "ali@test.com", password: "encodedPassword", role: Role.STUDENT)

        userRepository.findByEmail("ali@test.com") >> Optional.of(user)
        passwordEncoder.matches("password123", "encodedPassword") >> true
        jwtService.generateToken(user) >> "jwt-token"

        when:
        def result = authService.login(request)

        then:
        result.token == "jwt-token"
        result.email == "ali@test.com"
    }

    def "should throw BadCredentialsException when password does not match"() {
        given:
        def request = new LoginRequest(email: "ali@test.com", password: "wrongPassword")
        def user = new UserEntity(email: "ali@test.com", password: "encodedPassword")

        userRepository.findByEmail("ali@test.com") >> Optional.of(user)
        passwordEncoder.matches("wrongPassword", "encodedPassword") >> false

        when:
        authService.login(request)

        then:
        def ex = thrown(BadCredentialsException)
        ex.message == "Invalid email or password"
    }

    def "should change user role successfully when admin changes another user's role"() {
        given:
        def user = new UserEntity(id: 2L, email: "student@test.com", role: Role.STUDENT)
        userRepository.findById(2L) >> Optional.of(user)

        when:
        authService.changeRole(2L, Role.TEACHER, "admin@test.com")

        then:
        user.role == Role.TEACHER
        1 * userRepository.save(user)
    }

    def "should throw BusinessException when admin tries to change their own role"() {
        given:
        def admin = new UserEntity(id: 1L, email: "admin@test.com", role: Role.ADMIN)
        userRepository.findById(1L) >> Optional.of(admin)

        when:
        authService.changeRole(1L, Role.STUDENT, "admin@test.com")

        then:
        def ex = thrown(BusinessException)
        ex.message == "You cannot change your own role"
        0 * userRepository.save(_)
    }

    def "should throw ResourceNotFoundException when changing role for non-existent user"() {
        given:
        userRepository.findById(99L) >> Optional.empty()

        when:
        authService.changeRole(99L, Role.TEACHER, "admin@test.com")

        then:
        thrown(ResourceNotFoundException)
    }


}
