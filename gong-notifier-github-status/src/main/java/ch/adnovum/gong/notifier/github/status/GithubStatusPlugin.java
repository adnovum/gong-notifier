package ch.adnovum.gong.notifier.github.status;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import ch.adnovum.gong.notifier.GongNotifierPluginBase;
import ch.adnovum.gong.notifier.go.api.GoServerApi;
import ch.adnovum.gong.notifier.services.ConfigService;
import ch.adnovum.gong.notifier.services.SecretDecryptService;
import ch.adnovum.gong.notifier.util.GongUtil;
import com.google.gson.Gson;
import com.thoughtworks.go.plugin.api.annotation.Extension;
import com.thoughtworks.go.plugin.api.logging.Logger;

@Extension
public class GithubStatusPlugin extends GongNotifierPluginBase {

	private static final Logger LOGGER = Logger.getLoggerFor(GithubStatusPlugin.class);
	private static final String PLUGIN_ID = "ch.adnovum.gong.notifier.github.status";

	private Gson gson = new Gson();

	public GithubStatusPlugin() {
		super(PLUGIN_ID,
				PluginSettings.class,
				PluginSettings.FIELD_CONFIG,
				GongUtil.readResourceString("/plugin-settings.template.html"));
	}

	@Override
	protected void reinit() {
		PluginSettings settings = (PluginSettings) getSettings();
		LOGGER.info("Re-initializing with settings: " + gson.toJson(settings).
				replaceAll("\"restPassword\":\"[^ \"]*\"","\"restPassword\":\"***\""));

		GoServerApi api = new GoServerApi(settings.getServerUrl())
						.setAdminCredentials(settings.getRestUser(), settings.getRestPassword());
		ConfigService srv = new ConfigService(api);
		SecretDecryptService decSrv = new SecretDecryptService(new File(settings.getCipherKeyFile()));
		GithubClient ghClient = new GithubClient();

		List<String> githubUrls = Arrays.stream(settings.getGithubUrls().split(","))
			.map(String::trim)
			.collect(Collectors.toList());

		addListener(new GithubStatusNotificationListener(srv, decSrv, ghClient, settings.getServerDisplayUrl(), githubUrls));
	}
}
