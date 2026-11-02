package com.gamesup.game;

import com.gamesup.game.dto.GameRequest;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.game.dto.GameSearchCriteria;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GameService {

	Page<GameResponse> search(GameSearchCriteria criteria, Pageable pageable);

	GameResponse findById(Long id);

	/** Jeux correspondant aux identifiants, dans l'ordre fourni ; les identifiants inconnus sont ignorés. */
	List<GameResponse> findAllByIdsInOrder(List<Long> ids);

	GameResponse create(GameRequest request);

	GameResponse update(Long id, GameRequest request);

	void delete(Long id);
}
