package com.princewill.iroegbulam.todo.representation;

import com.princewill.iroegbulam.todo.entity.Todo;

public interface TodoRepresentation {

  Todo toEntity(TodoDto dto);

  TodoDto toDto(Todo todo);
}
