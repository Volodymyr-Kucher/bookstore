package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульний тест сервісу: репозиторій замокано, маппер реальний.
 */
class BookServiceImplTest {

    private final BookRepository repository = mock(BookRepository.class);
    private final BookMapper mapper = new BookMapper();
    private final BookService service = new BookServiceImpl(repository, mapper);

    private Book sampleBook() {
        return new Book(
                1L,
                "Кобзар",
                "Тарас Шевченко",
                new BigDecimal("250.00"),
                1840,
                "/covers/kobzar.jpg",
                "Збірка поетичних творів.",
                "Поезія"
        );
    }

    private BookRequest sampleRequest() {
        return new BookRequest(
                "Місто",
                "Валер'ян Підмогильний",
                new BigDecimal("220.00"),
                1928,
                "Проза",
                "/covers/misto.jpg",
                "Урбаністичний роман."
        );
    }

    @Test
    void findAll_withoutGenre_returnsAllBooks() {
        when(repository.findAll()).thenReturn(List.of(sampleBook()));

        List<BookCardDto> result = service.findAll(null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Кобзар");
        verify(repository).findAll();
        verify(repository, never()).findByGenre(any());
    }

    @Test
    void findAll_withBlankGenre_returnsAllBooks() {
        when(repository.findAll()).thenReturn(List.of(sampleBook()));

        List<BookCardDto> result = service.findAll("   ");

        assertThat(result).hasSize(1);
        verify(repository).findAll();
        verify(repository, never()).findByGenre(any());
    }

    @Test
    void findAll_withGenre_delegatesToFindByGenre() {
        when(repository.findByGenre("Поезія")).thenReturn(List.of(sampleBook()));

        List<BookCardDto> result = service.findAll("Поезія");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).author()).isEqualTo("Тарас Шевченко");
        verify(repository).findByGenre("Поезія");
        verify(repository, never()).findAll();
    }

    @Test
    void findById_returnsBookDetail() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleBook()));

        BookDetailDto detail = service.findById(1L);

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.title()).isEqualTo("Кобзар");
        assertThat(detail.genre()).isEqualTo("Поезія");
        assertThat(detail.year()).isEqualTo(1840);
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void create_savesBookAndReturnsAssignedId() {
        when(repository.save(any(Book.class))).thenAnswer(invocation -> {
            Book book = invocation.getArgument(0);
            book.setId(10L);
            return book;
        });

        BookDetailDto created = service.create(sampleRequest());

        assertThat(created.id()).isEqualTo(10L);
        assertThat(created.title()).isEqualTo("Місто");
        assertThat(created.author()).isEqualTo("Валер'ян Підмогильний");
        verify(repository).save(any(Book.class));
    }

    @Test
    void update_existingBook_updatesAndKeepsId() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleBook()));
        when(repository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookDetailDto updated = service.update(1L, sampleRequest());

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.title()).isEqualTo("Місто");
        assertThat(updated.genre()).isEqualTo("Проза");
        verify(repository).save(any(Book.class));
    }

    @Test
    void update_missingBook_throwsAndDoesNotSave() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, sampleRequest()))
                .isInstanceOf(BookNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_existingBook_succeeds() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missingBook_throwsWhenNotFound() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(BookNotFoundException.class);
    }
}
