package com.vietlnn.springbootlab;

import com.vietlnn.springbootlab.springboot.hibernate.jpa.dao.StudentDAO;
import com.vietlnn.springbootlab.springboot.hibernate.jpa.entity.Student;
import com.vietlnn.springbootlab.springboot.hibernate.jpa.entity.StudentSearchCriteria;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@Slf4j
@SpringBootApplication
public class SpringBootLabApplication {

  public static void main(String[] args) {
    SpringApplication.run(SpringBootLabApplication.class, args);
  }

  @Bean
  // CommandLineRunner is executed after the Spring Beans have been loaded
  public CommandLineRunner commandLineRunner(StudentDAO studentDAO) {
    return runner -> {
      createStudent(studentDAO, new Student("Viet", "Le Nguyen Ngoc", "vietlnn@gmail.com"));
      /*
      		createStudents(studentDAO);
           readStudent(studentDAO);
      		queryForStudents(studentDAO);
      		readStudentByLastName(studentDAO);
      		updateStudent(studentDAO);
      		deleteStudentById(studentDAO);
      		identifyStudents(studentDAO);
      		deleteStudentBySearchCriteria(studentDAO);
      		deleteAllStudents(studentDAO);
      */
    };
  }

  private void deleteAllStudents(StudentDAO studentDAO) {
    log.info("Deleting all students...");
    int numRowsDeleted = studentDAO.deleteAll();
    log.info("Deleted student number: {}", numRowsDeleted);
  }

  private void deleteStudentBySearchCriteria(StudentDAO studentDAO) {
    StudentSearchCriteria searchCriteria = new StudentSearchCriteria();
    searchCriteria.setFirstName("Marcus1");

    log.info("Deleting Student with SearchCriteria: {}", searchCriteria);
    studentDAO.deleteBySearchCriteria(searchCriteria);
  }

  private void identifyStudents(StudentDAO studentDAO) {
    StudentSearchCriteria searchCriteria = new StudentSearchCriteria();
    searchCriteria.setLastName("Aurelius");
    List<Student> foundStudents = studentDAO.identifyStudents(searchCriteria);
    log.info("Found Students size: {}", foundStudents.size());
    log.info("Found Students: {}", foundStudents);
  }

  private void deleteStudentById(StudentDAO studentDAO) {
    int studentIdToBeDeleted = 1;
    log.info("Deleting student with id '{}'...", studentIdToBeDeleted);
    studentDAO.delete(studentIdToBeDeleted);
  }

  private void updateStudent(StudentDAO studentDAO) {
    // retrieve student by ID
    int studentId = 1;
    log.info("Getting student with id: {}", studentId);
    Student foundStudent = studentDAO.findById(studentId);
    log.info("Updating student...");

    // change first name to "Scooby"
    foundStudent.setFirstName("Scooby");
    studentDAO.update(foundStudent);

    // display updated student
    log.info("Updated student: {}", foundStudent);
  }

  private void readStudentByLastName(StudentDAO studentDAO) {
    // retrieve students by lastName
    List<Student> students = studentDAO.findByLastName("Aurelius");

    // display list of students
    students.forEach(student -> log.info("{}", student));
  }

  private void queryForStudents(StudentDAO studentDAO) {
    // get list of students
    List<Student> students = studentDAO.findAll();

    // display list of students
    students.forEach(student -> log.info("{}", student));
  }

  private void readStudent(StudentDAO studentDAO) {
    // create student object
    Student student = new Student("Viet", "Le Nguyen Ngoc", "vietlnn@gmail.com");

    // save student object
    createStudent(studentDAO, student);

    // display student saved by its primary key
    Student foundStudent = studentDAO.findById(student.getId());
    log.info("Found student: {}", foundStudent);
  }

  private void createStudents(StudentDAO studentDAO) {
    // create students
    Student student1 = new Student("Marcus1", "Aurelius", "MarcusA@gmail.com", "test");
    Student student2 = new Student("Marcus2", "Aurelius", "MarcusA@gmail.com", "test");
    Student student3 = new Student("Marcus3", "Aurelius", "MarcusA@gmail.com", "test");
    List<Student> students = new ArrayList<>(Arrays.asList(student1, student2, student3));

    // create students
    for (Student student : students) {
      createStudent(studentDAO, student);
    }
  }

  private void createStudent(StudentDAO studentDAO, Student student) {

    // create the student object
    log.info("Creating new student object...");

    // save the student object
    log.info("Saving the student...");
    studentDAO.save(student);

    // display the saved student id
    log.info("Saved student. Generated id: {}", student.getId());
  }
}
