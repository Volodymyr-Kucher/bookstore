package com.ua.bookstore.service.mapper;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Модульний тест маппера Book ↔ DTO.
 */
class BookMapperTest {

    private final BookMapper mapper = new BookMapper();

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

    @Test
    void toCard_mapsCardFields() {
        BookCardDto card = mapper.toCard(sampleBook());

        assertThat(card.id()).isEqualTo(1L);
        assertThat(card.title()).isEqualTo("Кобзар");
        assertThat(card.author()).isEqualTo("Тарас Шевченко");
        assertThat(card.price()).isEqualByComparingTo("250.00");
        assertThat(card.coverUrl()).isEqualTo("/covers/kobzar.jpg");
    }

    @Test
    void toDetail_mapsAllFields() {
        BookDetailDto detail = mapper.toDetail(sampleBook());

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.title()).isEqualTo("Кобзар");
        assertThat(detail.author()).isEqualTo("Тарас Шевченко");
        assertThat(detail.price()).isEqualByComparingTo("250.00");
        assertThat(detail.year()).isEqualTo(1840);
        assertThat(detail.coverUrl()).isEqualTo("/covers/kobzar.jpg");
        assertThat(detail.description()).isEqualTo("Збірка поетичних творів.");
        assertThat(detail.genre()).isEqualTo("Поезія");
    }

    @Test
    void toDomain_mapsRequestFieldsWithoutId() {
        BookRequest request = new BookRequest(
                "Енеїда",
                "Іван Котляревський",
                new BigDecimal("210.00"),
                1798,
                "Поезія",
                "/covers/eneyida.jpg",
                "Бурлескно-травестійна поема."
        );

        Book book = mapper.toDomain(request);

        assertThat(book.getId()).isNull();
        assertThat(book.getTitle()).isEqualTo("Енеїда");
        assertThat(book.getAuthor()).isEqualTo("Іван Котляревський");
        assertThat(book.getPrice()).isEqualByComparingTo("210.00");
        assertThat(book.getYear()).isEqualTo(1798);
        assertThat(book.getGenre()).isEqualTo("Поезія");
        assertThat(book.getCoverUrl()).isEqualTo("/covers/eneyida.jpg");
        assertThat(book.getDescription()).isEqualTo("Бурлескно-травестійна поема.");
    }
}
