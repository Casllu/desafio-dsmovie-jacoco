package com.devsuperior.dsmovie.services;

import com.devsuperior.dsmovie.dto.MovieDTO;
import com.devsuperior.dsmovie.entities.MovieEntity;
import com.devsuperior.dsmovie.repositories.MovieRepository;
import com.devsuperior.dsmovie.services.exceptions.DatabaseException;
import com.devsuperior.dsmovie.services.exceptions.ResourceNotFoundException;
import com.devsuperior.dsmovie.tests.MovieFactory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(SpringExtension.class)
public class MovieServiceTests {
	
	@InjectMocks
	private MovieService service;

	@Mock
	private MovieRepository repository;

	private Long existingIdMovie, nonExistingIdMovie, dependentIdMovie;
	private String title;
	private MovieEntity movie;
	private MovieDTO movieDTO;
	private PageImpl<MovieEntity> page;


	@BeforeEach
	void setUp() throws Exception {
		existingIdMovie = 1L;
		nonExistingIdMovie = 2L;
		dependentIdMovie = 3L;

		title = "Test Movie";

		movie = MovieFactory.createMovieEntity();
		movieDTO = MovieFactory.createMovieDTO();
		page = new PageImpl<>(List.of(movie));

		Mockito.when(repository.searchByTitle(any(), (Pageable) any())).thenReturn(page);

		Mockito.when(repository.findById(existingIdMovie)).thenReturn(Optional.of(movie));
		Mockito.when(repository.findById(nonExistingIdMovie)).thenReturn(Optional.empty());

		Mockito.when(repository.save(any())).thenReturn(movie);

		Mockito.when(repository.getReferenceById(existingIdMovie)).thenReturn(movie);
		Mockito.when(repository.getReferenceById(nonExistingIdMovie)).thenThrow(EntityNotFoundException.class);

		Mockito.when(repository.existsById(existingIdMovie)).thenReturn(true);
		Mockito.when(repository.existsById(dependentIdMovie)).thenReturn(true);
		Mockito.when(repository.existsById(nonExistingIdMovie)).thenReturn(false);

		Mockito.doNothing().when(repository).deleteById(existingIdMovie);
		Mockito.doThrow(DataIntegrityViolationException.class).when(repository).deleteById(dependentIdMovie);

	}
	@Test
	public void findAllShouldReturnPagedMovieDTO() {
		Pageable pageable = PageRequest.of(0, 12);

		Page<MovieDTO> result = service.findAll(title, pageable);

		Assertions.assertNotNull(result);
		Assertions.assertEquals(result.getContent().getFirst().getTitle(), title);

	}
	
	@Test
	public void findByIdShouldReturnMovieDTOWhenIdExists() {
		MovieDTO movie = service.findById(existingIdMovie);

		Assertions.assertNotNull(movie);
		Assertions.assertEquals(movie.getId(), existingIdMovie);
		Assertions.assertEquals(movie.getTitle(), title);
	}
	
	@Test
	public void findByIdShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.findById(nonExistingIdMovie);
		});
	}
	
	@Test
	public void insertShouldReturnMovieDTO() {
		MovieDTO dto = service.insert(movieDTO);

		Assertions.assertNotNull(dto);
		Assertions.assertEquals(dto.getId(), existingIdMovie);

	}
	
	@Test
	public void updateShouldReturnMovieDTOWhenIdExists() {
		MovieDTO dto = service.update(existingIdMovie, movieDTO);

		Assertions.assertNotNull(dto);
		Assertions.assertEquals(dto.getId(), existingIdMovie);
		Assertions.assertEquals(dto.getTitle(), title);
	}
	
	@Test
	public void updateShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {

		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.update(nonExistingIdMovie, movieDTO);
		});
	}
	
	@Test
	public void deleteShouldDoNothingWhenIdExists() {
		Assertions.assertDoesNotThrow(() -> {
			service.delete(existingIdMovie);
		});
	}
	
	@Test
	public void deleteShouldThrowResourceNotFoundExceptionWhenIdDoesNotExist() {
		Assertions.assertThrows(ResourceNotFoundException.class, () -> {
			service.delete(nonExistingIdMovie);
		});
	}
	
	@Test
	public void deleteShouldThrowDatabaseExceptionWhenDependentId() {
		Assertions.assertThrows(DatabaseException.class, () -> {
			service.delete(dependentIdMovie);
		});
	}
}
