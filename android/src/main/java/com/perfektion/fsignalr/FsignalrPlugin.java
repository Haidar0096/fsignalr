package com.perfektion.fsignalr;

import static com.perfektion.fsignalr.FsignalrPluginUtils.getHubConnectionManagerDoesNotExistMessage;

import androidx.annotation.NonNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.flutter.embedding.engine.plugins.FlutterPlugin;

/**
 * FsignalrPlugin
 */
public class FsignalrPlugin implements FlutterPlugin, Messages.HubConnectionManagerNativeApi {
    private static long nextHubConnectionManagerCreationId = 1;

    // Used from the main thread and from the background threads of the native api methods.
    private final Map<Long, HubConnectionManager> hubConnectionManagers = new ConcurrentHashMap<>();

    private final Logger logger = LoggerFactory.getLogger(FsignalrPlugin.class);

    private FlutterPluginBinding flutterPluginBinding;

    @Override
    public void onAttachedToEngine(@NonNull FlutterPluginBinding flutterPluginBinding) {
        Messages.HubConnectionManagerNativeApi.setUp(flutterPluginBinding.getBinaryMessenger(), this);
        this.flutterPluginBinding = flutterPluginBinding;
    }

    @Override
    public void onDetachedFromEngine(@NonNull FlutterPluginBinding binding) {
        Messages.HubConnectionManagerNativeApi.setUp(binding.getBinaryMessenger(), null);
        this.flutterPluginBinding = null;
        clearResources();
    }

    @Override
    public void createHubConnectionManager(
            @NonNull Messages.CreateHubConnectionManagerMessage msg,
            @NonNull Messages.Result<Messages.HubConnectionManagerIdMessage> result
    ) {
        try {
            final long newHubConnectionManagerId = nextHubConnectionManagerCreationId++;
            HubConnectionManager hubConnectionManager = new HubConnectionManagerImpl(
                    msg,
                    flutterPluginBinding,
                    newHubConnectionManagerId
            );
            hubConnectionManagers.put(newHubConnectionManagerId, hubConnectionManager);
            logger.info("Created hub connection manager with id: {}, managers count is now: {}",
                    newHubConnectionManagerId,
                    hubConnectionManagers.size()
            );
            final Messages.HubConnectionManagerIdMessage successResult =
                    new Messages.HubConnectionManagerIdMessage
                            .Builder()
                            .setHubConnectionManagerId(newHubConnectionManagerId)
                            .build();
            result.success(successResult);
        } catch (Exception e) {
            logger.error("Error creating hub connection manager", e);
            result.error(e);
        }
    }

    @Override
    public void startHubConnection(@NonNull Messages.HubConnectionManagerIdMessage msg, @NonNull Messages.Result<String> result) {
        final Long id = msg.getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.startHubConnection(result);
    }

    @Override
    public void stopHubConnection(@NonNull Messages.HubConnectionManagerIdMessage msg, @NonNull Messages.VoidResult result) {
        final Long id = msg.getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.stopHubConnection(result);
    }

    @Override
    public void getConnectionId(@NonNull Messages.HubConnectionManagerIdMessage msg, @NonNull Messages.NullableResult<String> result) {
        final Long id = msg.getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.getConnectionId(result);
    }

    @Override
    public void getConnectionState(@NonNull Messages.HubConnectionManagerIdMessage msg, @NonNull Messages.Result<Messages.HubConnectionStateMessage> result) {
        final Long id = msg.getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.getConnectionState(result);
    }

    @Override
    public void invoke(@NonNull Messages.InvokeHubMethodMessage msg, @NonNull Messages.VoidResult result) {
        final Long id = msg.getHubConnectionManagerIdMessage().getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.invoke(msg.getMethodName(), msg.getArgs(), result);
    }

    @Override
    public void setBaseUrl(@NonNull Messages.SetBaseUrlMessage msg, @NonNull Messages.VoidResult result) {
        final Long id = msg.getHubConnectionManagerIdMessage().getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.setBaseUrl(msg.getBaseUrl(), result);
    }

    @Override
    public void disposeHubConnectionManager(@NonNull Messages.HubConnectionManagerIdMessage msg, @NonNull Messages.VoidResult result) {
        final Long id = msg.getHubConnectionManagerId();
        HubConnectionManager hubConnectionManager = hubConnectionManagers.get(id);
        if (hubConnectionManager == null) {
            result.error(new Throwable(getHubConnectionManagerDoesNotExistMessage(id)));
            return;
        }

        hubConnectionManager.dispose(result);
        hubConnectionManagers.remove(id);
    }

    private void clearResources() {
        for (var entry : hubConnectionManagers.entrySet()) {
            entry.getValue().dispose();
        }
        hubConnectionManagers.clear();
        logger.info("Disposed all hub connection managers");
    }
}
