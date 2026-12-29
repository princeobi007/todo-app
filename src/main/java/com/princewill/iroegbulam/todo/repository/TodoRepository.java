package com.princewill.iroegbulam.todo.repository;

import com.princewill.iroegbulam.todo.entity.Todo;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, UUID> {}
