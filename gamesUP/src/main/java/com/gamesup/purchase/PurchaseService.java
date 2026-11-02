package com.gamesup.purchase;

import com.gamesup.purchase.dto.PurchaseRequest;
import com.gamesup.purchase.dto.PurchaseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PurchaseService {

	/** Passe une commande : vérifie et décrémente le stock, fige le prix de chaque ligne. */
	PurchaseResponse create(Long userId, PurchaseRequest request);

	Page<PurchaseResponse> findByUser(Long userId, Pageable pageable);

	Page<PurchaseResponse> findAll(Pageable pageable);

	PurchaseResponse findById(Long id, Long requesterId, boolean requesterIsAdmin);

	/** Un client peut annuler sa commande tant qu'elle n'est pas payée ; un administrateur tant qu'elle n'est pas livrée. */
	PurchaseResponse cancel(Long id, Long requesterId, boolean requesterIsAdmin);

	PurchaseResponse updateStatus(Long id, PurchaseStatus status);

	PurchaseResponse archive(Long id);
}
