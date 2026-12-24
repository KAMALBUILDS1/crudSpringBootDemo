package in.strikes.crudSpringBootDemo.service;

import in.strikes.crudSpringBootDemo.dto.CreateStudentRequestDto;
import in.strikes.crudSpringBootDemo.dto.CreateStudentResponseDto;
import in.strikes.crudSpringBootDemo.dto.UpdateStudentRequestDto;
import in.strikes.crudSpringBootDemo.dto.UpdateStudentResponseDto;
import in.strikes.crudSpringBootDemo.entity.Student;
import in.strikes.crudSpringBootDemo.exception.DuplicateResourceException;
import in.strikes.crudSpringBootDemo.exception.ResourceNotFoundException;
import in.strikes.crudSpringBootDemo.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public CreateStudentResponseDto createStudent(CreateStudentRequestDto studentReqDto) {
        Student student = mapToEntity(studentReqDto);

        if(emailExists(student)) {
            throw new DuplicateResourceException("Student with email " + student.getEmail()
            + " already exists");
        }

        Student studentResp = studentRepository.save(student);

        return mapToDto(studentResp);
    }

    private CreateStudentResponseDto mapToDto(Student studentResp) {
        CreateStudentResponseDto responseDto = new CreateStudentResponseDto();

        responseDto.setId(studentResp.getId());
        responseDto.setName(studentResp.getName());
        responseDto.setEmail(studentResp.getEmail());
        responseDto.setSubject(studentResp.getSubject());
        responseDto.setRollNo(studentResp.getRollNo());
        responseDto.setAge(studentResp.getAge());
        responseDto.setMessage("Student saved successfully");
        responseDto.setCreatedAt(studentResp.getCreatedAt());
        responseDto.setUpdatedAt(studentResp.getUpdatedAt());

        return responseDto;
    }

    private Student mapToEntity(CreateStudentRequestDto studentReqDto) {
        Student student = new Student();

        student.setName(studentReqDto.getName());
        student.setEmail(studentReqDto.getEmail());
        student.setSubject(studentReqDto.getSubject());
        student.setAge(studentReqDto.getAge());
        student.setRollNo(studentReqDto.getRollNo());
        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());

        student.setDeleted(false);
        return student;
    }

    public CreateStudentResponseDto getStudent(Long id){
        Student studentResp = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        return mapToDto(studentResp);
    }

    public List<CreateStudentResponseDto> getAllStudent() {
        List<Student> studentList = studentRepository.findByDeletedIsFalse();
        return studentList.stream()
                .map(this::mapToDto)
                .toList();
    }

    public UpdateStudentResponseDto updateStudent(Long id , UpdateStudentRequestDto studentReq){
        Student existingStudent = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        existingStudent.setName(studentReq.getName());
        existingStudent.setRollNo(studentReq.getRollNo());
        existingStudent.setAge(studentReq.getAge());
        existingStudent.setSubject(studentReq.getSubject());
        existingStudent.setUpdatedAt(LocalDateTime.now());

        Student savedStudent = studentRepository.save(existingStudent);

        return mapToUpdatedDto(savedStudent);
    }

    private UpdateStudentResponseDto mapToUpdatedDto(Student savedStudent) {
        UpdateStudentResponseDto responseDto = new UpdateStudentResponseDto();

        responseDto.setId(savedStudent.getId());
        responseDto.setName(savedStudent.getName());
        responseDto.setSubject(savedStudent.getSubject());
        responseDto.setRollNo(savedStudent.getRollNo());
        responseDto.setAge(savedStudent.getAge());
        responseDto.setEmail(savedStudent.getEmail());
        responseDto.setMessage("Student updated successfully");
        responseDto.setUpdatedAt(savedStudent.getUpdatedAt());

        return responseDto;
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        studentRepository.delete(student);
    }

    public void deleteStudentSoftly(Long id) {
        Student student = studentRepository
                .findByIdAndDeletedIsFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student with id " + id + " not found"));

        student.setDeleted(true);
        student.setUpdatedAt(LocalDateTime.now());
        studentRepository.save(student);
    }

    private boolean emailExists (Student student ) {
        return studentRepository.existsByEmail(student.getEmail());
    }
}
