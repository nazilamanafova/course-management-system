package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.requestDto.GroupCreateRequest
import com.example.coursemanagementsystem.dto.responseDto.GroupResponse
import com.example.coursemanagementsystem.entity.CourseEntity
import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.enums.GroupStatus
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.mapper.GroupMapper
import com.example.coursemanagementsystem.repository.CourseGroupRepository
import com.example.coursemanagementsystem.repository.CourseRepository
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import spock.lang.Specification
import spock.lang.Subject

import java.time.LocalDate

class GroupServiceImplSpec extends Specification {
    CourseGroupRepository courseGroupRepository = Mock()
    CourseRepository courseRepository = Mock()
    GroupMapper groupMapper = Mock()

    @Subject
    GroupServiceImpl groupService = new GroupServiceImpl(courseGroupRepository, courseRepository, groupMapper)

    def "should create group successfully when start date is before end date"() {
        given:
        def course = new CourseEntity(id: 1L)
        def request = new GroupCreateRequest(
                name: "Java-2027",
                courseId: 1L,
                capacity: 15,
                totalSessions: 24,
                startDate: LocalDate.of(2027, 1, 10),
                endDate: LocalDate.of(2027, 6, 10)
        )
        def groupEntity = new CourseGroupEntity(name: "Java-2027")
        def savedGroup = new CourseGroupEntity(id: 2L, name: "Java-2027")
        def expectedResponse = new GroupResponse(id: 2L, name: "Java-2027")

        courseRepository.findById(1L) >> Optional.of(course)
        groupMapper.toEntity(request, course) >> groupEntity
        groupMapper.toResponse(savedGroup) >> expectedResponse

        when:
        def result = groupService.create(request)

        then:
        1 * courseGroupRepository.save(groupEntity) >> savedGroup
        result == expectedResponse
    }

    def "should throw BusinessException when start date is after end date"() {
        given:
        def course = new CourseEntity(id: 1L)
        def request = new GroupCreateRequest(
                courseId: 1L,
                startDate: LocalDate.of(2027, 6, 10),
                endDate: LocalDate.of(2027, 1, 10)
        )
        courseRepository.findById(1L) >> Optional.of(course)

        when:
        groupService.create(request)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Start date must be before end date"
    }

    def "should return paginated and filtered groups"() {
        given:
        def pageable = PageRequest.of(0, 10)
        def group = new CourseGroupEntity(id: 1L, name: "Java-2027", status: GroupStatus.OPEN)
        def response = new GroupResponse(id: 1L, name: "Java-2027")
        def page = new PageImpl<>([group], pageable, 1)

        courseGroupRepository.findAll(_ as org.springframework.data.jpa.domain.Specification, pageable) >> page
        groupMapper.toResponse(group) >> response

        when:
        def result = groupService.getAll("Java", GroupStatus.OPEN, 1L, null, pageable)

        then:
        result.totalElements == 1
        result.content[0] == response
    }

    def "should change group capacity when new capacity is greater than or equal to enrolledCount"() {
        given:
        def group = new CourseGroupEntity(id: 2L, capacity: 10, enrolledCount: 5)
        def response = new GroupResponse(id: 2L, capacity: 20)

        courseGroupRepository.findById(2L) >> Optional.of(group)
        groupMapper.toResponse(group) >> response

        when:
        def result = groupService.changeCapacity(2L, 20)

        then:
        1 * courseGroupRepository.save(group) >> group
        group.capacity == 20
        result == response
    }

    def "should throw BusinessException when new capacity is less than enrolledCount"() {
        given:
        def group = new CourseGroupEntity(id: 2L, capacity: 10, enrolledCount: 8)
        courseGroupRepository.findById(2L) >> Optional.of(group)

        when:
        groupService.changeCapacity(2L, 5)

        then:
        thrown(BusinessException)
        0 * courseGroupRepository.save(_)
    }

    def "should throw ResourceNotFoundException when group is not found by id"() {
        given:
        courseGroupRepository.findById(99L) >> Optional.empty()

        when:
        groupService.getById(99L)

        then:
        thrown(ResourceNotFoundException)
    }
}
