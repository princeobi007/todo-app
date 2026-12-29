package com.princewill.iroegbulam.todo.representation;

import com.princewill.iroegbulam.todo.entity.Todo;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class TodoMapper implements TodoRepresentation {

  @Override
  public Todo toEntity(TodoDto dto) {
    Objects.requireNonNull(dto, "dto must not be null");
    Todo todo = new Todo(dto.title(), dto.description());
    if (dto.status() != null) {
      todo.setStatus(dto.status());
    }
    return todo;
  }

  @Override
  public TodoDto toDto(Todo todo) {
    Objects.requireNonNull(todo, "todo must not be null");
    return new TodoDto(
        todo.getId(),
        todo.getTitle(),
        todo.getDescription(),
        todo.getCreatedAt(),
        todo.getUpdatedAt(),
        todo.getStatus());
  }
}
