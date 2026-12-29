package dev.thekimcreates.curvify.client;

import dev.thekimcreates.curvify.placement.PsdType;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.registry.Registries;;

final class PlatformPickerScreen extends Screen {
   // apparently not in use anymore
   // private static final int COLUMNS = 14;
   // private static final int ROWS = 7;
   // private static final int SLOT = 20;
   // private static final int PAGE = 98;
   private final Screen parent;
   private final Consumer<Identifier> select;
   private final List<PlatformPickerScreen.Material> materials;
   private List<PlatformPickerScreen.Material> results;
   private int row;
   private int left;
   private int top;
   private ButtonWidget previous;
   private ButtonWidget next;
   private TextFieldWidget search;

   PlatformPickerScreen(Screen parent, Consumer<Identifier> select) {
      super(Text.translatable("curvify.platform_picker"));
      this.parent = parent;
      this.select = select;
      this.materials = Registries.ITEM
         .getIds()
         .stream()
         .filter(PlatformPickerScreen::isPlatformItem)
         .map(id -> new PlatformPickerScreen.Material(id, ((Item)Registries.ITEM.get(id)).getDefaultStack()))
         .sorted(Comparator.comparing(PlatformPickerScreen.Material::name).thenComparing(PlatformPickerScreen.Material::id))
         .toList();
   }

   static boolean isPlatformItem(Identifier id) {
      if (!PsdType.isPsdItem(id) && Registries.ITEM.get(id) instanceof BlockItem item) {
         BlockState state = item.getBlock().getDefaultState();
         return !state.isAir() && !state.hasBlockEntity();
      } else {
         return false;
      }
   }

   protected void init() {
      this.left = (this.width - 280) / 2;
      this.top = (this.height - 230) / 2;
      String query = this.search == null ? "" : this.search.getText();
      Text hint = Text.translatable("curvify.platform_search");
      this.search = (TextFieldWidget)this.addDrawableChild(new TextFieldWidget(this.textRenderer, this.left, this.top + 23, 280, 20, hint));
      this.search.setPlaceholder(hint);
      this.search.setMaxLength(80);
      this.search.setText(query);
      this.search.setChangedListener(this::filter);
      this.previous = (ButtonWidget)this.addDrawableChild(
         ButtonWidget.builder(Text.literal("<"), b -> this.scroll(-7)).dimensions(this.left, this.top + 202, 30, 20).build()
      );
      this.next = (ButtonWidget)this.addDrawableChild(
         ButtonWidget.builder(Text.literal(">"), b -> this.scroll(7)).dimensions(this.left + 250, this.top + 202, 30, 20).build()
      );
      this.addDrawableChild(
         ButtonWidget.builder(Text.translatable("curvify.cancel"), b -> this.close())
            .dimensions(this.left + 90, this.top + 202, 100, 20)
            .build()
      );
      this.filter(query);
      this.setInitialFocus(this.search);
   }

   private void filter(String query) {
      String key = query.trim().toLowerCase(Locale.ROOT);
      this.results = this.materials.stream().filter(m -> m.name.contains(key)).toList();
      this.row = 0;
      this.scroll(0);
   }

   private void scroll(int rows) {
      int limit = Math.max(0, (this.results.size() + 14 - 1) / 14 - 7);
      this.row = Math.max(0, Math.min(limit, this.row + rows));
      this.previous.active = this.row > 0;
      this.next.active = this.row < limit;
   }

   private int resultAt(double x, double y) {
      x -= this.left;
      y -= this.top + 52;
      if (!(x < 0.0) && !(y < 0.0) && !(x >= 280.0) && !(y >= 140.0)) {
         int i = (this.row + (int)y / 20) * 14 + (int)x / 20;
         return i < this.results.size() ? i : -1;
      } else {
         return -1;
      }
   }

   /*
   public void renderBackground(DrawContext context) {
      super.renderBackground(context);
      context.fill(this.left - 12, this.top - 2, this.left + 292, this.top + 232, 0xFF111111);
      context.fill(this.left - 10, this.top, this.left + 290, this.top + 230, 0xFFC6C6C6);
   }
   */

   public void render(DrawContext context, int mouseX, int mouseY, float delta) {

      this.renderBackground(context);
      context.fill(this.left - 12, this.top - 2, this.left + 292, this.top + 232, 0xFF111111);
      context.fill(this.left - 10, this.top, this.left + 290, this.top + 230, 0xFFC6C6C6);

      context.drawText(this.textRenderer, this.title, this.left, this.top + 8, 0x00404040, false);

      super.render(context, mouseX, mouseY, delta);

      for (int i = 0; i < 98; i++) {
         int x = this.left + i % 14 * 20;
         int y = this.top + 52 + i / 14 * 20;
         PsdPropertiesScreen.drawSlot(context, x, y);
         int index = this.row * 14 + i;
         if (index < this.results.size()) {
            context.drawItem(this.results.get(index).stack, x + 2, y + 2);
         }
      }

      if (this.results.isEmpty()) {
         context.drawCenteredTextWithShadow(this.textRenderer, Text.translatable("curvify.no_blocks"), this.width / 2, this.top + 116, 16777215);
      }

      int hover = this.resultAt(mouseX, mouseY);
      if (hover >= 0) {
         context.drawItemTooltip(this.textRenderer, this.results.get(hover).stack, mouseX, mouseY);
      }
   }

   public boolean mouseClicked(double x, double y, int button) {
      int index = this.resultAt(x, y);
      if (index >= 0 && button == 0) {
         this.select.accept(this.results.get(index).id);
         this.close();
         return true;
      } else {
         return super.mouseClicked(x, y, button);
      }
   }

   public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
      this.scroll((int)(-Math.signum(vertical)));
      return true;
   }

   public void close() {
      this.client.setScreen(this.parent);
   }

   public boolean shouldPause() {
      return false;
   }

   private record Material(Identifier id, ItemStack stack, String name) {
      Material(Identifier id, ItemStack stack) {
         this(id, stack, stack.getName().getString().toLowerCase(Locale.ROOT));
      }
   }
}
