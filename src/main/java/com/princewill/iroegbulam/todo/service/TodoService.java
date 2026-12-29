package com.princewill.iroegbulam.todo.service;

import com.princewill.iroegbulam.todo.entity.Todo;
import com.princewill.iroegbulam.todo.repository.TodoRepository;
import com.princewill.iroegbulam.todo.representation.TodoDto;
import com.princewill.iroegbulam.todo.representation.TodoRepresentation;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class TodoService {

  private final TodoRepository todoRepository;
  private final TodoRepresentation todoRepresentation;

  public TodoDto createTodo(TodoDto dto) {
    Todo todo = todoRepresentation.toEntity(dto);
    return todoRepresentation.toDto(todoRepository.save(todo));
  }

  @Transactional(readOnly = true)
  public List<TodoDto> getAllTodos() {
    return todoRepository.findAll().stream().map(todoRepresentation::toDto).toList();
  }

  @Transactional(readOnly = true)
  public TodoDto getTodoById(UUID id) {
    return todoRepresentation.toDto(findTodo(id));
  }

  public TodoDto updateTodo(UUID id, TodoDto dto) {
    Todo existingTodo = findTodo(id);
    Todo updatedTodo = todoRepresentation.toEntity(dto);

    existingTodo.setTitle(updatedTodo.getTitle());
    existingTodo.setDescription(updatedTodo.getDescription());
    existingTodo.setStatus(updatedTodo.getStatus());

    return todoRepresentation.toDto(todoRepository.save(existingTodo));
  }

  public void deleteTodo(UUID id) {
    todoRepository.delete(findTodo(id));
  }

  private Todo findTodo(UUID id) {
    return todoRepository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Todo not found: " + id));
  }
}
