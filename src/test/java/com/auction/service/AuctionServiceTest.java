package com.auction.service;

import com.auction.domain.AppUser;
import com.auction.domain.Auction;
import com.auction.domain.Role;
import com.auction.repository.AppUserRepository;
import com.auction.repository.AuctionRepository;
import com.auction.web.form.AuctionForm;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuctionServiceTest {

    @Mock
    private AuctionRepository auctions;

    @Mock
    private AppUserRepository users;

    @InjectMocks
    private AuctionService service;

    @Test
    void createAssignsSellerAndCopiesFormValues() {
        AppUser seller = new AppUser("seller1", "s@x", "hash", "Ivan Horvat", Role.SELLER);
        when(users.findByUsername("seller1")).thenReturn(Optional.of(seller));
        when(auctions.save(any(Auction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuctionForm form = validForm();
        form.setTitle("  Vintage cameras  ");

        service.create(form);

        ArgumentCaptor<Auction> saved = ArgumentCaptor.forClass(Auction.class);
        verify(auctions).save(saved.capture());
        Auction auction = saved.getValue();
        assertThat(auction.getSeller()).isSameAs(seller);
        assertThat(auction.getTitle()).isEqualTo("Vintage cameras");
        assertThat(auction.getOriginalEndsAt()).isEqualTo(auction.getEndsAt());
        assertThat(auction.getAntiSnipeWindowSec()).isEqualTo(60);
        assertThat(auction.getExtensionSec()).isEqualTo(30);
    }

    @Test
    void updateOfMissingAuctionThrowsNotFound() {
        when(auctions.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, validForm()))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteOfMissingAuctionDeletesNothing() {
        when(auctions.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(NotFoundException.class);
        verify(auctions, never()).delete(any());
    }

    @Test
    void endMustBeAfterStart() {
        AuctionForm form = validForm();
        assertThat(service.endsAfterStart(form)).isTrue();

        form.setEndsAt(form.getStartsAt());
        assertThat(service.endsAfterStart(form)).isFalse();

        form.setEndsAt(form.getStartsAt().minusHours(1));
        assertThat(service.endsAfterStart(form)).isFalse();
    }

    private AuctionForm validForm() {
        AuctionForm form = new AuctionForm();
        form.setTitle("Vintage cameras");
        form.setDescription("Film cameras");
        form.setStartsAt(LocalDateTime.of(2026, 12, 1, 10, 0));
        form.setEndsAt(LocalDateTime.of(2026, 12, 8, 10, 0));
        form.setAntiSnipeWindowSec(60);
        form.setExtensionSec(30);
        return form;
    }
}