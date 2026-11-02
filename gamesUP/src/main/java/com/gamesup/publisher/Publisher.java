package com.gamesup.publisher;

import com.gamesup.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "publishers")
@Getter
@Setter
@NoArgsConstructor
public class Publisher extends BaseEntity {

	@Column(nullable = false, unique = true, length = 100)
	private String name;

	public Publisher(String name) {
		this.name = name;
	}
}
