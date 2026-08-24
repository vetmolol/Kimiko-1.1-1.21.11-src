package rtx.kimiko.api.mods.acountswiher.ru.vidtu.ias.screen;

import java.util.ArrayList;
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
    private final List<ButtonWidget> rowWidgets = new ArrayList<>();
    private TextFieldWidget nickField;
    private int scrollOffset;
    private int listTop;
    private int listWidth;

    public AccountScreen(Screen parent) {
        super(Text.literal("Account Switcher"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.rowWidgets.clear();
        this.scrollOffset = 0;

        int centerX = this.width / 2;
        this.listWidth = 240;

        this.nickField = new TextFieldWidget(this.textRenderer, centerX - 120, 40, 160, 20, Text.literal("Никнейм"));
        this.nickField.setMaxLength(16);
        this.nickField.setPlaceholder(Text.literal("Никнейм для входа...").formatted(Formatting.DARK_GRAY));
        this.addSelectableChild(this.nickField);
        this.setInitialFocus(this.nickField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Войти офлайн"), b -> this.loginOffline())
                .dimensions(centerX + 44, 40, 96, 20).build());

        this.listTop = 70;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> this.scroll(-1))
                .dimensions(centerX + this.listWidth / 2 + 6, this.listTop, 16, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> this.scroll(1))
                .dimensions(centerX + this.listWidth / 2 + 6, this.listTop + 20, 16, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> {
            if (this.client != null) {
                this.client.setScreen(this.parent);
            }
        }).dimensions(centerX - 100, this.height - 28, 200, 20).build());

        this.rebuildAccountRows();
    }

    private void scroll(int direction) {
        List<Account> accounts = IasService.accounts();
        int maxOffset = Math.max(0, accounts.size() - VISIBLE_ROWS);
        this.scrollOffset = Math.max(0, Math.min(maxOffset, this.scrollOffset + direction));
        this.rebuildAccountRows();
    }

    private void rebuildAccountRows() {
        for (ButtonWidget widget : this.rowWidgets) {
            this.remove(widget);
        }
        this.rowWidgets.clear();

        List<Account> accounts = IasService.accounts();
        int centerX = this.width / 2;
        int rowX = centerX - this.listWidth / 2;

        int shown = Math.min(VISIBLE_ROWS, accounts.size() - this.scrollOffset);
        for (int i = 0; i < shown; i++) {
            Account account = accounts.get(this.scrollOffset + i);
            int rowY = this.listTop + i * ROW_HEIGHT;

            ButtonWidget loginBtn = ButtonWidget.builder(
                    Text.literal(account.name() + " (" + account.type() + ")"),
                    b -> this.loginAs(account)
            ).dimensions(rowX, rowY, this.listWidth - 42, 20).build();
            this.addDrawableChild(loginBtn);
            this.rowWidgets.add(loginBtn);

            ButtonWidget deleteBtn = ButtonWidget.builder(Text.literal("X").formatted(Formatting.RED), b -> this.deleteAccount(account))
                    .dimensions(rowX + this.listWidth - 40, rowY, 20, 20).build();
            this.addDrawableChild(deleteBtn);
            this.rowWidgets.add(deleteBtn);
        }
    }

    private void loginOffline() {
        String name = this.nickField.getText().trim();
        if (name.isEmpty()) {
            ChatMessage.brandmessage("Введите никнейм.");
            return;
        }
        IasService.addOffline(name);
        List<Account> accounts = IasService.accounts();
        Account added = accounts.stream()
                .filter(acc -> acc.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
        if (added != null) {
            this.loginAs(added);
        }
        this.rebuildAccountRows();
    }

    private void loginAs(Account account) {
        account.login(new LoginHandler() {
            @Override
            public void error(Throwable throwable) {
                ChatMessage.brandmessage("Не удалось войти: " + throwable.getMessage());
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
                ChatMessage.brandmessage("Выполнен вход как " + loginData.name());
            }

            @Override
            public CompletableFuture<String> password() {
                return CompletableFuture.completedFuture(null);
            }
        });
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private void deleteAccount(Account account) {
        IasService.remove(account);
        int maxOffset = Math.max(0, IasService.accounts().size() - VISIBLE_ROWS);
        this.scrollOffset = Math.min(this.scrollOffset, maxOffset);
        this.rebuildAccountRows();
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
