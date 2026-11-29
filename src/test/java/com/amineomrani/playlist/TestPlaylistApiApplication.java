package com.amineomrani.playlist;

import org.springframework.boot.SpringApplication;

public class TestPlaylistApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(PlaylistApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
