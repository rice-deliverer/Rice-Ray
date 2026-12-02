package com.example;

import com.example.xray.XrayClient;
import net.fabricmc.api.ClientModInitializer;

public class ExampleModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		XrayClient.init();
	}
}
