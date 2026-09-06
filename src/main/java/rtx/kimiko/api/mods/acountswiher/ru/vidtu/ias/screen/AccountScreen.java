package rtx.kimiko.api.mods.acountswiher.ru.vidtu.ias.screen;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import rtx.kimiko.api.mods.acountswiher.IasService;
import rtx.kimiko.api.mods.acountswiher.ru.vidtu.ias.account.Account;
import rtx.kimiko.api.mods.acountswiher.ru.vidtu.ias.auth.LoginData;
import rtx.kimiko.api.mods.acountswiher.ru.vidtu.ias.auth.handlers.LoginHandler;
import rtx.kimiko.utils.chat.ChatMessage;

public final class AccountScreen extends Screen {
    private static final int ROW_HEIGHT = 22;
    private static final int VISIBLE_ROWS = 5;

    private final Screen parent;
    private TextFieldWidget nickField;
    private int scrollOffset;
    private int listTop;
    private int listWidth;
    private String statusLine = "";

    public AccountScreen(Screen parent) {
        super(Text.literal("Account Switcher"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.scrollOffset = Math.max(0, Math.min(this.scrollOffset, Math.max(0, IasService.accounts().size() - VISIBLE_ROWS)));

        int centerX = this.width / 2;
        this.listWidth = 260;
        this.listTop = 74;

        String keepNick = this.nickField != null ? this.nickField.getText() : "";
        this.nickField = new TextFieldWidget(this.textRenderer, centerX - 120, 40, 160, 20, Text.literal("Никнейм"));
        this.nickField.setMaxLength(16);
        this.nickField.setPlaceholder(Text.literal("Никнейм для входа...").formatted(Formatting.DARK_GRAY));
        this.nickField.setText(keepNick);
        this.addSelectableChild(this.nickField);
        this.setInitialFocus(this.nickField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Войти офлайн"), b -> this.loginOffline())
                .dimensions(centerX + 44, 40, 96, 20).build());

        List<Account> accounts = IasService.accounts();
        if (accounts.size() > VISIBLE_ROWS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> this.scroll(-1))
                    .dimensions(centerX + this.listWidth / 2 + 6, this.listTop, 16, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> this.scroll(1))
                    .dimensions(centerX + this.listWidth / 2 + 6, this.listTop + 20, 16, 20).build());
        }

        int rowX = centerX - this.listWidth / 2;
        int shown = Math.min(VISIBLE_ROWS, accounts.size() - this.scrollOffset);
        for (int i = 0; i < shown; i++) {
            int index = this.scrollOffset + i;
            Account account = accounts.get(index);
            int rowY = this.listTop + i * ROW_HEIGHT;
            boolean selected = IasService.isRememberedAccount(account);

            ButtonWidget loginBtn = ButtonWidget.builder(
                    Text.literal((selected ? "» " : "") + account.name() + " (" + account.type() + ")").formatted(selected ? Formatting.GREEN : Formatting.WHITE),
                    b -> this.loginAs(account)
            ).dimensions(rowX + 40, rowY, this.listWidth - 82, 20).build();
            this.addDrawableChild(loginBtn);

            this.addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> this.moveUp(account))
                    .dimensions(rowX, rowY, 18, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> this.moveDown(account))
                    .dimensions(rowX + 20, rowY, 18, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("X").formatted(Formatting.RED), b -> this.deleteAccount(account))
                    .dimensions(rowX + this.listWidth - 40, rowY, 20, 20).build());
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> {
            if (this.client != null) {
                this.client.setScreen(this.parent);
            }
        }).dimensions(centerX - 100, this.height - 28, 200, 20).build());
    }

    private void scroll(int direction) {
        List<Account> accounts = IasService.accounts();
        int maxOffset = Math.max(0, accounts.size() - VISIBLE_ROWS);
        this.scrollOffset = Math.max(0, Math.min(maxOffset, this.scrollOffset + direction));
        this.clearAndInit();
    }

    private void moveUp(Account account) {
        IasService.moveUp(account);
        this.clearAndInit();
    }

    private void moveDown(Account account) {
        IasService.moveDown(account);
        this.clearAndInit();
    }

    private void loginOffline() {
        String name = this.nickField.getText().trim();
        if (name.isEmpty()) {
            this.statusLine = "Введите никнейм.";
            return;
        }
        IasService.addOffline(name);
        Account added = IasService.accounts().stream()
                .filter(acc -> acc.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
        if (added != null) {
            this.loginAs(added);
        } else {
            this.clearAndInit();
        }
    }

    private void loginAs(Account account) {
        try {
            account.login(new LoginHandler() {
                @Override
                public void error(Throwable throwable) {
                    AccountScreen.this.statusLine = "Не удалось войти: " + throwable.getMessage();
                }

                @Override
                public boolean cancelled() {
                    return false;
                }

                @Override
                public void stage(String str, Object... objects) {
                }

                @Override
                public void success(LoginData loginData, boolean fromCache) {
                    IasService.apply(loginData);
                    IasService.rememberLastAccount(account, loginData.online());
                    AccountScreen.this.statusLine = "Выполнен вход как " + loginData.name();
                    ChatMessage.brandmessage("Выполнен вход как " + loginData.name());
                }

                @Override
                public CompletableFuture<String> password() {
                    return CompletableFuture.completedFuture(null);
                }
            });
        } catch (Exception e) {
            this.statusLine = "Ошибка входа: " + e.getMessage();
        }
        this.clearAndInit();
    }

    private void deleteAccount(Account account) {
        IasService.remove(account);
        this.clearAndInit();
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
        this.nickField.render(context, mouseX, mouseY, delta);

        if (!this.statusLine.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(this.statusLine).formatted(Formatting.GRAY),
                    this.width / 2, 60, 0xFFFFFF);
        }

        if (IasService.accounts().isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("Нет сохранённых аккаунтов").formatted(Formatting.DARK_GRAY),
                    this.width / 2, this.listTop + 24, 0xAAAAAA);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
