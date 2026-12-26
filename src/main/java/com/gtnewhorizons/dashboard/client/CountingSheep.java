package com.gtnewhorizons.dashboard.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.gtnewhorizons.dashboard.DashboardOtherConfig;
import com.gtnewhorizons.dashboard.client.infotext.ServerInfoTags;
import com.gtnewhorizons.dashboard.server.DashboardNetwork;
import com.gtnewhorizons.dashboard.server.StayAwakePacket;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * <pre>
 *              🐑
 *          ·       ·
 *        ·     ╫     ·   🐑  🐑
 * ─────────────╫────────────────────
 * </pre>
 *
 * Sheep jump over a fence while you lie in bed. With Dashboard on the server you only fall asleep once you press the
 * button or counted them all, elsewhere they show until the night is skipped as usual.
 */

@SideOnly(Side.CLIENT)
@EventBusSubscriber(side = Side.CLIENT)
public final class CountingSheep {

    private static final int BUTTON_ID = -7340922;
    private static final int BUTTON_WIDTH = 200;
    /** Right above vanilla's Leave Bed button. */
    private static final int BUTTON_BOTTOM = 64;

    private static final float BLOCKS_PER_SCREEN_HEIGHT = 8;
    private static final float GROUND_HEIGHT = 0.6f;
    private static final float COUNTER_BLOCKS_ABOVE_GROUND = 3.5f;
    private static final float TEXT_SCALE = 2;
    private static final float TEXT_LINE_HEIGHT = 22;
    private static final float SCENE_Z = 100;
    private static final float VIEW_PITCH = 15;
    private static final float VIEW_YAW = -25;

    private static final float FIRST_JUMP_SECONDS = 4;
    private static final float SECONDS_BETWEEN_SHEEP = 2;
    private static final float BLOCKS_PER_SECOND = 2.5f;
    private static final float JUMP_HEIGHT = 1.4f;
    /** From the fence to where a sheep takes off or lands, in blocks. */
    private static final float JUMP_REACH = 1.5f;
    private static final float JUMP_TILT = 20;
    private static final float LEG_SWING_PER_BLOCK = 4;
    private static final float LEG_SWING_AMOUNT = 0.5f;
    /** Minecraft's angle for looking to the right of the screen. */
    private static final float WALK_YAW = -90;
    private static final int WHITE = 0;
    private static final int WOOL_COLORS = 16;
    /** One in this many sheep is a baby. */
    private static final int BABY_RARITY = 10;
    /** One in this many sheep is rainbow, and one in this many upside down. */
    private static final int SPECIAL_RARITY = 40;
    private static final String RAINBOW_NAME = "jeb_";
    private static final String UPSIDE_DOWN_NAME = "Dinnerbone";
    private static final int TICKS_PER_SECOND = 20;
    private static final ResourceLocation SHEEP_SOUND = new ResourceLocation("mob.sheep.say");

    /** After this many you fall asleep on your own. */
    private static final int SHEEP_COUNT = 100;
    private static final float LAST_LANDING_SECONDS = (SHEEP_COUNT - 1) * SECONDS_BETWEEN_SHEEP
        + JUMP_REACH / BLOCKS_PER_SECOND;
    private static final float MESSAGE_SECONDS = 3;

    private static boolean comingTonight;
    private static Flock flock;
    private static GuiButton sleepButton;
    private static boolean stayingAwake;

    private CountingSheep() {}

    /** A new count each night if they come at all, and no old world kept in memory by its sheep. */
    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (flock != null && player != null && player.isPlayerSleeping()) {
            // Another screen opened in bed, the count goes on after it
            return;
        }
        flock = null;
        stayingAwake = false;
        comingTonight = event.gui instanceof GuiSleepMP && DashboardOtherConfig.countingSheep
            && Math.random() * 100 < DashboardOtherConfig.countingSheepChance;
    }

    /** Also comes when the window is resized. */
    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!comingTonight || !(event.gui instanceof GuiSleepMP)) {
            return;
        }
        boolean canStayAwake = ServerInfoTags.canStayAwakeInBed();
        if (flock == null) {
            flock = new Flock();
            if (canStayAwake) {
                setStayingAwake(true);
            }
        }
        if (canStayAwake) {
            sleepButton = GuiHelpers.button(
                BUTTON_ID,
                (event.gui.width - BUTTON_WIDTH) / 2,
                BUTTON_WIDTH,
                StatCollector.translateToLocal("dashboard.counting_sheep.sleep"));
            sleepButton.yPosition = event.gui.height - BUTTON_BOTTOM;
            sleepButton.enabled = stayingAwake;
            event.buttonList.add(sleepButton);
        }
    }

    @SubscribeEvent
    public static void onButtonPressed(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (event.gui instanceof GuiSleepMP && event.button.id == BUTTON_ID) {
            goToSleep();
        }
    }

    /** Before the screen, so its buttons stay on top. */
    @SubscribeEvent
    public static void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Pre event) {
        if (flock != null && event.gui instanceof GuiSleepMP) {
            flock.draw(event.gui.width, event.gui.height);
            if (stayingAwake && flock.isDone()) {
                goToSleep();
            }
        }
    }

    /** With a wide view, like from Speed, Minecraft shows your own body from the inside. */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (flock != null && event.entityPlayer == mc.thePlayer && mc.gameSettings.thirdPersonView == 0) {
            event.setCanceled(true);
        }
    }

    private static void goToSleep() {
        setStayingAwake(false);
        sleepButton.enabled = false;
    }

    private static void setStayingAwake(boolean stayAwake) {
        stayingAwake = stayAwake;
        DashboardNetwork.getChannel()
            .sendToServer(new StayAwakePacket(stayAwake));
    }

    /** Everything follows from the time in bed: where each sheep is and how many jumped. */
    private static final class Flock {

        private final long startMillis = Minecraft.getSystemTime();
        /** Drawn once for each sheep on the screen, never added to the world. */
        private final EntitySheep sheep = new EntitySheep(Minecraft.getMinecraft().theWorld);
        private final Random random = new Random();
        private final List<Look> looks = new ArrayList<>();
        /** How many sheep already made their sound. */
        private int heard;

        private Flock() {
            sheep.renderYawOffset = sheep.prevRenderYawOffset = WALK_YAW;
            sheep.rotationYawHead = sheep.prevRotationYawHead = WALK_YAW;
            sheep.limbSwingAmount = sheep.prevLimbSwingAmount = LEG_SWING_AMOUNT;
        }

        private void draw(int width, int height) {
            float blockSize = height / BLOCKS_PER_SCREEN_HEIGHT;
            float groundY = height * GROUND_HEIGHT;
            float sinceFirstJump = getSecondsSinceFirstJump();
            // Rainbow sheep change color with their age
            sheep.ticksExisted = (int) ((sinceFirstJump + FIRST_JUMP_SECONDS) * TICKS_PER_SECOND);
            // One more block, so sheep come and go past the edge of the screen
            float secondsToEdge = (width / 2f / blockSize + 1) / BLOCKS_PER_SECOND;

            startScene(width / 2f, groundY, blockSize);
            drawFence();
            int first = Math
                .max(0, MathHelper.ceiling_float_int((sinceFirstJump - secondsToEdge) / SECONDS_BETWEEN_SHEEP));
            int end = countSheep(sinceFirstJump + secondsToEdge);
            for (int index = first; index < end; index++) {
                drawSheep(index, (sinceFirstJump - index * SECONDS_BETWEEN_SHEEP) * BLOCKS_PER_SECOND);
            }
            endScene();

            float textY = groundY - COUNTER_BLOCKS_ABOVE_GROUND * blockSize;
            int jumped = countSheep(sinceFirstJump);
            if (jumped > 0) {
                drawText(
                    StatCollector.translateToLocalFormatted("dashboard.counting_sheep.counter", jumped),
                    width / 2f,
                    textY);
            }
            if (sinceFirstJump >= LAST_LANDING_SECONDS) {
                drawText(
                    StatCollector.translateToLocal("dashboard.counting_sheep.enough"),
                    width / 2f,
                    textY + TEXT_LINE_HEIGHT);
            }

            int takenOff = countSheep(sinceFirstJump + JUMP_REACH / BLOCKS_PER_SECOND);
            if (takenOff > heard) {
                heard = takenOff;
                playSheepSound(getLook(takenOff - 1).baby);
            }
        }

        private float getSecondsSinceFirstJump() {
            return (Minecraft.getSystemTime() - startMillis) / 1000f - FIRST_JUMP_SECONDS;
        }

        /** Once the last one landed and there was time to read the message. */
        private boolean isDone() {
            return getSecondsSinceFirstJump() >= LAST_LANDING_SECONDS + MESSAGE_SECONDS;
        }

        private static int countSheep(float sinceFirst) {
            return MathHelper.clamp_int(MathHelper.floor_float(sinceFirst / SECONDS_BETWEEN_SHEEP) + 1, 0, SHEEP_COUNT);
        }

        /** Pitched a bit differently each time and higher for babies, like sheep in the world. */
        private void playSheepSound(boolean baby) {
            float pitch = (baby ? 1.5f : 1) + (random.nextFloat() - random.nextFloat()) * 0.2f;
            Minecraft.getMinecraft()
                .getSoundHandler()
                .playSound(PositionedSoundRecord.func_147674_a(SHEEP_SOUND, pitch));
        }

        /** From here on in blocks, with the fence's foot at 0 and up as positive. */
        private static void startScene(float x, float y, float blockSize) {
            GL11.glPushMatrix();
            GL11.glTranslatef(x, y, SCENE_Z);
            GL11.glScalef(blockSize, -blockSize, blockSize);
            GL11.glColor4f(1, 1, 1, 1);
            RenderHelper.enableStandardItemLighting();
        }

        private static void endScene() {
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glPopMatrix();
        }

        /** Seen a bit from above and from the front. */
        private static void turnToView() {
            GL11.glRotatef(VIEW_PITCH, 1, 0, 0);
            GL11.glRotatef(VIEW_YAW, 0, 1, 0);
        }

        private static void drawFence() {
            GL11.glPushMatrix();
            turnToView();
            GL11.glTranslatef(0, 0.5f, 0);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationBlocksTexture);
            RenderBlocks.getInstance()
                .renderBlockAsItem(Blocks.fence, 0, 1);
            GL11.glPopMatrix();
        }

        /** @param x blocks from the fence, negative before the jump */
        private void drawSheep(int index, float x) {
            float jump = MathHelper.clamp_float(x / JUMP_REACH, -1, 1);
            boolean inAir = Math.abs(jump) < 1;
            Look look = getLook(index);
            // Below 0 is a baby
            sheep.setGrowingAge(look.baby ? -1 : 0);
            sheep.setFleeceColor(look.fleeceColor);
            sheep.setCustomNameTag(look.name);
            sheep.limbSwing = x * LEG_SWING_PER_BLOCK;

            // Or the skin gets the wool color of the sheep before
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glPushMatrix();
            GL11.glTranslatef(x, JUMP_HEIGHT * (1 - jump * jump), 0);
            turnToView();
            if (inAir) {
                GL11.glRotatef(-JUMP_TILT * jump, 0, 0, 1);
            }
            // Not through the render manager, which would add a shadow
            RenderManager.instance.getEntityRenderObject(sheep)
                .doRender(sheep, 0, 0, 0, 0, 1);
            // Drawing a mob leaves the light map on, which would darken the next sheep and the buttons
            OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
            GL11.glPopMatrix();
        }

        private Look getLook(int index) {
            while (looks.size() <= index) {
                looks.add(new Look(random));
            }
            return looks.get(index);
        }

        private static void drawText(String text, float centerX, float y) {
            int textWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(text);
            PreviewDrawing.drawScaledString(
                text,
                centerX - textWidth * TEXT_SCALE / 2,
                y,
                TEXT_SCALE,
                ColorUtils.text.getColor());
        }
    }

    /** Half of the sheep are white, the others any color. Some are babies, and rarely one is rainbow or upside down. */
    private static final class Look {

        private final boolean baby;
        private final int fleeceColor;
        /** Empty for most, or one of the names Minecraft draws in a special way. */
        private final String name;

        private Look(Random random) {
            baby = random.nextInt(BABY_RARITY) == 0;
            fleeceColor = random.nextBoolean() ? WHITE : 1 + random.nextInt(WOOL_COLORS - 1);
            name = switch (random.nextInt(SPECIAL_RARITY)) {
                case 0 -> RAINBOW_NAME;
                case 1 -> UPSIDE_DOWN_NAME;
                default -> "";
            };
        }
    }
}
