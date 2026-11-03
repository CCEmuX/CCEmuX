package net.clgd.ccemux.init;

import java.nio.file.Path;
import java.util.OptionalInt;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import dan200.computercraft.core.CoreConfig;
import dan200.computercraft.core.apis.http.NettyHttp;
import dan200.computercraft.core.apis.http.options.Action;
import dan200.computercraft.core.apis.http.options.AddressRule;
import net.clgd.ccemux.api.config.ConfigProperty;
import net.clgd.ccemux.api.config.Group;

public class UserConfigCCTweaked extends UserConfig {
	private final ConfigProperty<Integer> computerThreads = property("computerThreads", int.class, 1)
		.setName("Computer thread count")
		.setDescription("Set the number of threads computers can run on. A higher number means more computers can run at once, but may induce lag.\n" +
			"Please note that some mods may not work with a thread count higher than 1. Use with caution.");

	private final Group http = group("http")
		.setName("HTTP API")
		.setDescription("Additional config options relating to the HTTP API");

	private final ConfigProperty<Boolean> httpWebsocketEnabled = http.property("websocketEnabled", boolean.class, CoreConfig.httpWebsocketEnabled)
		.setName("Enable websockets")
		.setDescription("Enable use of http websockets. This requires \"httpEnable\" to also be true.");

	private final ConfigProperty<Integer> httpMaxRequests = http.property("max_requests", int.class, NettyHttp.DEFAULT_CONFIG.maxRequests())
		.setName("Maximum concurrent requests")
		.setDescription("The number of http requests a computer can make at one time. Additional requests will be queued, and sent when the running requests have finished. Set to 0 for unlimited.");

	private final ConfigProperty<Integer> httpMaxWebsockets = http.property("max_websockets", int.class, NettyHttp.DEFAULT_CONFIG.maxWebsockets())
		.setName("Maximum concurrent websockets")
		.setDescription("The number of websockets a computer can have open at one time. Set to 0 for unlimited.");

	public UserConfigCCTweaked(Path dataDir, Path assetDir, Path computerDir) {
		super(dataDir, assetDir, computerDir);
	}

	public int getComputerThreads() {
		return computerThreads.get();
	}


	/**
	 * Set up our properties to sync to CC:T.
	 *
	 * @param http The {@link NettyHttp} instance.
	 */
	public void setup(NettyHttp http) {
		maximumFilesOpen.addAndFireListener((o, n) -> CoreConfig.maximumFilesOpen = n);
		defaultComputerSettings.addAndFireListener((o, n) -> CoreConfig.defaultComputerSettings = n);

		httpWebsocketEnabled.addAndFireListener((o, n) -> CoreConfig.httpWebsocketEnabled = n);

		BiConsumer<Object, Object> httpListener = (oldVal, newVal) -> {
			http.setConfig(new NettyHttp.Config(
				httpEnabled.get(),
				Stream.concat(
					Stream.of(httpBlacklist.get()).map((x) -> AddressRule.parse(x, OptionalInt.empty(), Action.DENY.toPartial())),
					Stream.of(httpWhitelist.get()).map((x) -> AddressRule.parse(x, OptionalInt.empty(), Action.ALLOW.toPartial()))
				).toList(),
				httpMaxRequests.get(),
				httpMaxWebsockets.get(),
				NettyHttp.DEFAULT_CONFIG.downloadBandwidth(),
				NettyHttp.DEFAULT_CONFIG.uploadBandwidth(),
				null
			));
		};
		httpEnabled.addAndFireListener(httpListener);
		httpWhitelist.addAndFireListener(httpListener);
		httpBlacklist.addAndFireListener(httpListener);
		httpMaxRequests.addAndFireListener(httpListener);
		httpMaxWebsockets.addAndFireListener(httpListener);
	}
}
