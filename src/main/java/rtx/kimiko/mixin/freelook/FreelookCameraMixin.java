package rtx.kimiko.mixin.freelook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rtx.kimiko.api.mods.freelook.CameraOverriddenEntity;
import rtx.kimiko.api.mods.freelook.FreeLookState;

@Mixin(net.minecraft.client.render.Camera.class)

public abstract class FreelookCameraMixin {
    @Unique
    private boolean freelookFirstTime = true;
    @Shadow
    private Entity focusedEntity;

    @Shadow
    protected abstract void method_19325(float var1, float var2);

    @Inject(method="update", at={@At(value="INVOKE", target="Lnet/minecraft/client/render/Camera;method_19325(FF)V", ordinal=0, shift=At.Shift.AFTER)}, require = 0)
    public void freelook_lockRotation(CallbackInfo ci) {
        if (FreeLookState.active && this.focusedEntity instanceof ClientPlayerEntity) {
            CameraOverriddenEntity cameraOverriddenEntity = (CameraOverriddenEntity)(Object)this.focusedEntity;
            if (this.freelookFirstTime && MinecraftClient.getInstance().player != null) {
                cameraOverriddenEntity.freelook_setCameraPitch(MinecraftClient.getInstance().player.getPitch());
                cameraOverriddenEntity.freelook_setCameraYaw(MinecraftClient.getInstance().player.getYaw());
                this.freelookFirstTime = false;
            }
            this.method_19325(cameraOverriddenEntity.freelook_getCameraYaw(), cameraOverriddenEntity.freelook_getCameraPitch());
        }
        if (!FreeLookState.active && this.focusedEntity instanceof ClientPlayerEntity) {
            this.freelookFirstTime = true;
        }
    }

    @Inject(method="update", at={@At(value="TAIL")}, require = 0)
    public void freelook_forceRotation(CallbackInfo ci) {
        if (FreeLookState.active && this.focusedEntity instanceof ClientPlayerEntity) {
            CameraOverriddenEntity cameraOverriddenEntity = (CameraOverriddenEntity)(Object)this.focusedEntity;
            this.method_19325(cameraOverriddenEntity.freelook_getCameraYaw(), cameraOverriddenEntity.freelook_getCameraPitch());
        }
    }
}

