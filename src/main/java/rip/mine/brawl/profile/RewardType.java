package rip.mine.brawl.profile;

import lombok.Getter;

public enum RewardType {

	MONEY("Coins"),
	BASIC_KEY("Basic Key");
	
	@Getter private final String name;
	
	RewardType(String name) {
		this.name = name;
	}
	
}
