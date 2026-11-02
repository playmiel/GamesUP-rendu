package com.gamesup.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class InventoryTest {

	@Test
	void decreaseAndIncreaseStock() {
		Inventory inventory = new Inventory(null, 5);
		inventory.decrease(3);
		inventory.increase(1);
		assertThat(inventory.getQuantity()).isEqualTo(3);
		assertThat(inventory.canSupply(3)).isTrue();
		assertThat(inventory.canSupply(4)).isFalse();
	}

	@Test
	void cannotDecreaseBelowZero() {
		Inventory inventory = new Inventory(null, 1);
		assertThatThrownBy(() -> inventory.decrease(2)).isInstanceOf(IllegalStateException.class);
		assertThat(inventory.getQuantity()).isEqualTo(1);
	}
}
