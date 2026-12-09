package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.responseDto.GroupResponse
import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.GroupStatus
import com.example.coursemanagementsystem.enums.Role
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.mapper.GroupMapper
import com.example.coursemanagementsystem.repository.CourseGroupRepository
import com.example.coursemanagementsystem.repository.UserRepository
import spock.lang.Specification
import spock.lang.Subject

import java.time.LocalDate

class TeacherAssignmentServiceImplSpec extends Specification{
    CourseGroupRepository courseGroupRepository = Mock()
    UserRepository userRepository = Mock()
    GroupMapper groupMapper = Mock()

    @Subject
    TeacherAssignmentServiceImpl teacherAssignmentService = new TeacherAssignmentServiceImpl(
            courseGroupRepository,
            userRepository,
            groupMapper
    )

    def "should assign teacher to group successfully when no schedule overlap exists"() {
        given:
        def group = new CourseGroupEntity(
                id: 2L,
                status: GroupStatus.OPEN,
                startDate: LocalDate.of(2027, 1, 10),
                endDate: LocalDate.of(2027, 6, 10)
        )
        def teacher = new UserEntity(id: 8L, role: Role.TEACHER)
        def expectedResponse = new GroupResponse(id: 2L, teacherId: 8L)

        courseGroupRepository.findById(2L) >> Optional.of(group)
        userRepository.findById(8L) >> Optional.of(teacher)
        courseGroupRepository.findByTeacherId(8L) >> []
        groupMapper.toResponse(group) >> expectedResponse

        when:
        def result = teacherAssignmentService.assignTeacher(2L, 8L)

        then:
        1 * courseGroupRepository.save(group) >> group
        group.teacher == teacher
        result == expectedResponse
    }
    def "should throw BusinessException when user is not a teacher"() {
        given:
        def group = new CourseGroupEntity(id: 2L, status: GroupStatus.OPEN)
        def student = new UserEntity(id: 6L, role: Role.STUDENT)

        courseGroupRepository.findById(2L) >> Optional.of(group)
        userRepository.findById(6L) >> Optional.of(student)

        when:
        teacherAssignmentService.assignTeacher(2L, 6L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "User is not a teacher"
    }

    def "should throw BusinessException when teacher is already assigned to this group"() {
        given:
        def teacher = new UserEntity(id: 8L, role: Role.TEACHER)
        def group = new CourseGroupEntity(id: 2L, status: GroupStatus.OPEN, teacher: teacher)

        courseGroupRepository.findById(2L) >> Optional.of(group)
        userRepository.findById(8L) >> Optional.of(teacher)

        when:
        teacherAssignmentService.assignTeacher(2L, 8L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Teacher is already assigned to this group"
    }
    def "should throw BusinessException when teacher has an overlapping group in the same period"() {
        given:
        def teacher = new UserEntity(id: 8L, role: Role.TEACHER)
        def targetGroup = new CourseGroupEntity(
                id: 2L,
                status: GroupStatus.OPEN,
                startDate: LocalDate.of(2027, 2, 1),
                endDate: LocalDate.of(2027, 5, 1)
        )
        def existingGroup = new CourseGroupEntity(
                id: 1L,
                status: GroupStatus.OPEN,
                startDate: LocalDate.of(2027, 1, 1),
                endDate: LocalDate.of(2027, 4, 1)
        )

        courseGroupRepository.findById(2L) >> Optional.of(targetGroup)
        userRepository.findById(8L) >> Optional.of(teacher)
        courseGroupRepository.findByTeacherId(8L) >> [existingGroup]

        when:
        teacherAssignmentService.assignTeacher(2L, 8L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Teacher has another group in the same period"
    }
    def "should return teacher groups list by email"() {
        given:
        def teacher = new UserEntity(id: 8L, email: "teacher@test.com")
        def group = new CourseGroupEntity(id: 2L)
        def response = new GroupResponse(id: 2L)

        userRepository.findByEmail("teacher@test.com") >> Optional.of(teacher)
        courseGroupRepository.findByTeacherId(8L) >> [group]
        groupMapper.toResponse(group) >> response

        when:
        def result = teacherAssignmentService.getMyGroups("teacher@test.com")

        then:
        result.size() == 1
        result[0] == response
    }

    def "should throw ResourceNotFoundException when teacher is not found by email"() {
        given:
        userRepository.findByEmail("missing@test.com") >> Optional.empty()

        when:
        teacherAssignmentService.getMyGroups("missing@test.com")

        then:
        thrown(ResourceNotFoundException)
    }
}
