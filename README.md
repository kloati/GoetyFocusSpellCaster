# GoetyFocusSpellCaster

**26.12** · Minecraft 1.20.1 · Forge 47.3.22 · Java 17 · MIT

[中文](#zh) · [English](#en) · [API](#api) · [示例 / Examples](#examples) · [构建 / Build](#build)

<a id="zh"></a>
## 中文开发指南

让生物从自己的聚晶袋选择并施放 Goety 或附属模组的法术。库处理虚拟法杖、施法回调、装备判定、冷却、背包和界面。生物的阵营、目标、动画、法术来源、消耗和配置由接入方决定。单独安装本库不会给原版生物添加 AI。

### 三种接入方式

1. **直接使用聚晶袋**。在已有的 `Mob` 子类实现 `FocusCaster`，每个实体持有一份 `FocusSpellData` 和一个 `FocusBagHandler`。注册 `FocusCastGoal`，指定攻击目标，在服务端每刻调用一次 `getFocusCastState().tick()`。[基础示例](#bag) 包含保存和读取。
2. **扩展施法逻辑**。构造 `FocusCastGoal` 时可直接设置时长、冷却、距离和法杖等参数。需要自定义选槽或按法术动态调整参数时可继承该类。[自定义 Goal](#goal) 会优先使用第一个可用槽，并限制连发次数。
3. **完全控制施法时机**。接入已有的动作控制器时，实现 `GoetyFocusSpellCaster` 并保存一个 `FocusCast`。在动画关键帧执行 Goety 回调。如果生物通过自定义逻辑提供聚晶，可以省去聚晶袋。[动画示例](#animation) 展示手动引导和释放。

为长袍、王冠和套装添加判定时，直接在实体上覆写与 Goety 同名的无参方法。`true` 强制通过，`false` 强制不通过，`null` 沿用原判断。只需覆写有需求的方法，详见[装备示例](#curios)。

### 环境与分发

使用官方映射、Goety 2.5.61.1 和 Curios Forge 5.14.1+1.20.1 测试。两端均需 Goety 与 Curios。若宿主已内置本库，玩家无需额外安装。普通依赖则需要在客户端与服务端的 `mods` 目录中放置本库。按[依赖示例](#dependency)设置开发环境，多个模组内置时统一使用 `com.k1sak1:goetyfocusspellcaster` 坐标和实际兼容的版本范围。请保留 Jar 内的类和 Mixin 注册。

<a id="en"></a>
## English developer guide

Give a mob its own bag of foci and let it cast spells from Goety or an add-on. The library manages virtual wands, spell callbacks, equipment checks, cooldowns, inventory and screens. The host mod controls faction, targeting, animation, spell sources, costs and configuration. Installing the library alone adds no AI to vanilla mobs.

### Three ways to integrate

1. **Use the default bag goal**. Implement `FocusCaster` in an existing `Mob` subclass. Give each instance a `FocusSpellData` and `FocusBagHandler`. Register `FocusCastGoal`, supply a target and call `getFocusCastState().tick()` once per server tick. See the [bag example](#bag) for persistence.
2. **Customize the goal**. Configure timing, cooldowns, range and wand when constructing `FocusCastGoal`. Subclass it for custom selection or per-spell adjustments. The [example goal](#goal) prioritizes the first eligible slot and limits the number of shots.
3. **Drive spells from animation**. Implement `GoetyFocusSpellCaster` and keep one `FocusCast` for the current action. Invoke Goety callbacks at keyframes. A custom focus source can work without a bag. See the [animation example](#animation).

For robes, crowns and sets, override the matching no-argument method on the mob. Return `true` to grant the check, `false` to deny it or `null` to keep Goety's original behavior. Only override the checks you need. See the [equipment example](#curios).

### Environment and distribution

Tested with official mappings, Goety 2.5.61.1 and Curios Forge 5.14.1+1.20.1. Install Goety and Curios on both sides. When a host embeds the library, players already have it. For regular dependencies, put the library Jar in the client and server `mods` directories. Follow the [dependency example](#dependency) and use the same JarJar coordinates `com.k1sak1:goetyfocusspellcaster` across mods with a compatible version range. Keep the classes and Mixin registration inside the library Jar.

<a id="api"></a>
## 项目结构 / API map

`com.k1sak1.goetyfocusspellcaster` · [模组入口 / Mod entry point](src/main/java/com/k1sak1/goetyfocusspellcaster/FocusCasterMod.java)

| 入口 / Class | 中文 | English |
| --- | --- | --- |
| [GoetyFocusSpellCaster](src/main/java/com/k1sak1/goetyfocusspellcaster/api/GoetyFocusSpellCaster.java) | 施法者基础接口，暴露生物、施法状态和当前法术名。 | Base mob interface for casting state and current spell name. |
| [FocusSpellData](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusSpellData.java) | 每个实体独立的虚拟法杖、计时器和冷却状态。 | Per-entity virtual wand, timers and cooldown state. |
| [FocusBagHolder](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusBagHolder.java) | 提供背包、标题和服务端开包入口。可单独用于存储。 | Inventory, title and server-side opening. Usable on its own for storage. |
| [FocusCaster](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusCaster.java) | 同时实现前述两个接口，提供施法开关、阻塞及学派过滤。 | Combines both interfaces with enable, blocking and eligibility hooks. |
| [FocusBagHandler](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusBagHandler.java) · [FocusBagUtil](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusBagUtil.java) | 容量、物品过滤、NBT、清空和掉落。 | Capacity, insertion filter, NBT, clearing and drops. |
| [FocusCastState](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusCastState.java) | 单个聚晶按物品类型共享冷却，另设公共冷却。 | Cooldowns shared by item type and a separate post-cast delay. |
| [FocusCastGoal](src/main/java/com/k1sak1/goetyfocusspellcaster/goal/FocusCastGoal.java) | 在合适的槽位中随机轮换并执行一次施法。 | Shuffles eligible slots and drives a cast. |
| [FocusCastSettings](src/main/java/com/k1sak1/goetyfocusspellcaster/goal/FocusCastSettings.java) | 为每个 Goal 独立配置时序、冷却、目标和特效。 | Per-goal timing, cooldowns, targeting and effects. |
| [FocusCast](src/main/java/com/k1sak1/goetyfocusspellcaster/api/FocusCast.java) | 构建法杖，运行瞬发、定时、蓄力和吐息回调。 | Builds wands and runs instant, timed, charging and breath callbacks. |
| [CurioOverrides](src/main/java/com/k1sak1/goetyfocusspellcaster/api/CurioOverrides.java) · [CurioCheck](src/main/java/com/k1sak1/goetyfocusspellcaster/api/CurioCheck.java) | 72 个同名判定、分组规则和虚拟饰品查询。 | 72 named checks, shared policies and virtual curio lookup. |
| [FocusBagMenu](src/main/java/com/k1sak1/goetyfocusspellcaster/menu/FocusBagMenu.java) · [FocusBagScreen](src/main/java/com/k1sak1/goetyfocusspellcaster/client/FocusBagScreen.java) | 同步槽位和页码，复用 Goety 界面资源。 | Synchronizes slots and pages using Goety GUI assets. |
| [Mixin](src/main/java/com/k1sak1/goetyfocusspellcaster/mixin) | 桥接 `LivingEntity` 使用物品状态、`WandUtil.findWand`、`CuriosFinder`。 | Bridges active item state, wand lookup and equipment checks. |

<a id="examples"></a>
## 接入示例 / Examples

<a id="dependency"></a>
### 1. ForgeGradle 与 JarJar / ForgeGradle and JarJar

将 `goetyfocusspellcaster-26.12.jar` 放进项目的 `libs/`。示例使用 26.12 构建。JarJar 和 Forge 的运行时版本范围均为 `[26.12,)`，包含 26.12 和所有更高版本。普通依赖保留 `implementation` 即可。内置分发时同时启用 JarJar，发布 `jarJar` 对应的重混淆成品。

Place `goetyfocusspellcaster-26.12.jar` in `libs/`. This example builds against 26.12. Both JarJar and Forge use `[26.12,)` at runtime, accepting 26.12 and all later versions. Keep the `implementation` line for a normal dependency. To embed it, enable JarJar as well and distribute its reobfuscated artifact.

```groovy
repositories {
    flatDir { dir 'libs' }
}

jarJar.enable()
dependencies {
    def caster = 'com.k1sak1:goetyfocusspellcaster:26.12'
    implementation fg.deobf(caster)
    jarJar(caster) {
        jarJar.ranged(it, '[26.12,)')
        transitive = false
    }
}

tasks.named('jarJar') {
    manifest.from(tasks.jar.manifest)
    finalizedBy 'reobfJarJar'
}
```

在调用方的 `META-INF/mods.toml` 中将 `examplemod` 换成自己的模组 ID。

Replace `examplemod` with your mod ID in the consumer's `META-INF/mods.toml`.

```toml
[[dependencies.examplemod]]
modId="goetyfocusspellcaster"
mandatory=true
versionRange="[26.12,)"
ordering="AFTER"
side="BOTH"
```

<a id="bag"></a>
### 2. 从聚晶袋施法 / Cast from a bag

下面的类可以编译为现有生物的基类。注册实体、属性、渲染和目标选择由你的模组负责。服务端通过 `getFocusBag().insertItem(0, stack, false)` 放入聚晶，返回值是未放入的物品。

Use this class as a base for a mob. Supply entity registration, attributes, rendering and target selection in your mod. On the server, call `getFocusBag().insertItem(0, stack, false)` to add a focus. The return value contains the remainder.

```java
import com.k1sak1.goetyfocusspellcaster.api.FocusBagHandler;
import com.k1sak1.goetyfocusspellcaster.api.FocusCaster;
import com.k1sak1.goetyfocusspellcaster.api.FocusSpellData;
import com.k1sak1.goetyfocusspellcaster.goal.FocusCastGoal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public abstract class BagMage extends PathfinderMob implements FocusCaster {
    private final FocusSpellData spells = new FocusSpellData();
    private final FocusBagHandler bag = new FocusBagHandler(FocusBagHandler.DEFAULT_SLOTS, this::isFocusAllowed);

    protected BagMage(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override public FocusSpellData getSpellData() { return spells; }
    @Override public FocusBagHandler getFocusBag() { return bag; }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new FocusCastGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            getFocusCastState().tick();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("FocusBag", bag.serializeNBT());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("FocusBag", Tag.TAG_COMPOUND)) {
            bag.deserializeNBT(tag.getCompound("FocusBag"));
        }
    }
}
```

#### 容量、交互与掉落 / Capacity, interaction and drops

| 构造 / Constructor | 行为 / Behavior |
| --- | --- |
| `new FocusBagHandler()` | 默认 10 格，使用小袋界面。 / Defaults to 10 slots with the small bag screen. |
| `new FocusBagHandler(20)` | 20 格大背包界面。 / The large pack screen with 20 slots. |
| `new FocusBagHandler(47, this::isFocusAllowed)` | 按 20、20、7 格分页，自定义插入过滤器。 / Pages of 20, 20 and 7 with a custom insertion filter. |

- `resize(n)` 设置当前可见的容量，最少 10 格。底层至少保留 20 格以兼容原存档。缩容会隐藏物品，扩容可恢复。`serializeNBT()` 保存全部格子，`deserializeNBT()` 按构造时或 `resize` 设置的容量开放格子。如果容量随生物升级而变化，请另外保存等级或容量，并在读档时恢复。改变容量后需重新打开菜单。
- `resize(n)` sets active capacity with a minimum of 10 slots. Storage keeps at least 20 for old saves. Shrinking hides items and expanding restores them. `serializeNBT()` persists all stored slots. `deserializeNBT()` respects the active size from construction or `resize`. Save rank or capacity separately if it changes as a mob levels up. Reopen the menu after resizing.
- 在服务端校验主人和交互权限后调用 `openFocusBag(ServerPlayer)`，用 `getFocusBagTitle()` 修改标题。菜单会检查存活、距离、维度、容量和当前页。每格最多一件。`insertItem` 执行过滤，`setStackInSlot` 直接写入，调用方需要自行校验。施法可选择所有启用格子，玩家的快速移动限于当前页。
- Verify ownership and access on the server before calling `openFocusBag(ServerPlayer)`. Override `getFocusBagTitle()` for custom titles. The menu checks life state, reach, dimension, capacity and page. Each slot holds one item. Use `insertItem` for filtered insertion and validate inputs yourself when using `setStackInSlot`. AI can select any active slot. Shift-click targets the current page.
- 死亡或转换时使用 `FocusBagUtil.createDrops(bag)` 获取所有非空页对应的 Goety 掉落物，包含隐藏物品。Goety 物品保留第 0 格。对每件物品调用 `dropToOwner(entity, owner, stack)`，完成后只调用一次 `clear(bag)`。单包入口 `createDrop` 在需要多个背包时会抛出异常以避免丢失物品。
- For death or conversion, `FocusBagUtil.createDrops(bag)` returns one Goety item per populated page, including hidden items. Goety reserves item slot zero. Call `dropToOwner(entity, owner, stack)` for each drop, then `clear(bag)` once. The single-item `createDrop` method throws if multiple packs are needed to prevent silent loss.

<a id="curios"></a>
### 3. 长袍、王冠与套装 / Robes, crowns and sets

下列方法可直接写在实现 `GoetyFocusSpellCaster` 的生物类中。这里的冰霜长袍只在生物处于细雪中时强制生效，其他时候继续执行原判定。

Put these methods in any `GoetyFocusSpellCaster`. The frost robe example grants the effect while the mob is in powdered snow and defers to Goety elsewhere.

```java
@Override public Boolean hasUnholySet() { return true; }
@Override public Boolean hasUndeadCrown() { return false; }
@Override public Boolean hasFrostRobes() { return isInPowderSnow ? Boolean.TRUE : null; }
```

- 可覆写的 72 个方法见 [CurioOverrides](src/main/java/com/k1sak1/goetyfocusspellcaster/api/CurioOverrides.java)。两个风系判定 `hasWindyRobes` 和 `hasWindRobes` 相互独立。要保证整套生效就覆写相应的 `has...Set()`。没有覆写的套装判定可能继续在内部调用单件判定。不要在覆写方法内部再次调用同名的 `CuriosFinder` 方法，以免递归。
- See [CurioOverrides](src/main/java/com/k1sak1/goetyfocusspellcaster/api/CurioOverrides.java) for all 72 hooks. The two wind checks are separate. Override the matching set method to guarantee a set result. An unmodified set check may call individual piece checks internally. Calling the same `CuriosFinder` method inside its override causes recursion.
- 多个判定共用规则时可以覆写 `checkCurio(CurioCheck check)`，其余分支返回 `check.query(this)` 继续调用同名方法。若直接返回 `null`，则直接交回 Goety。需要给 `findCurio` 和 `hasCurio` 的物品与谓词重载提供实际物品时，可覆写 `findFocusCurio`。返回匹配的物品、`ItemStack.EMPTY` 或 `null`，分别代表找到、强制找不到和使用原查询。
- For shared policies, override `checkCurio(CurioCheck check)` and use `check.query(this)` for the remaining named methods. Returning `null` goes straight to Goety. Override `findFocusCurio` to supply a stack for both item and predicate overloads of `findCurio` and `hasCurio`. Return a matching stack, `ItemStack.EMPTY` to force a miss, or `null` for the original lookup.

```java
@Override
public net.minecraft.world.item.ItemStack findFocusCurio(
        java.util.function.Predicate<net.minecraft.world.item.ItemStack> filter) {
    var equipped = getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
    return !equipped.isEmpty() && filter.test(equipped) ? equipped : null;
}
```

Goety 2.5.61.1 的 `SummonSpell.NetherPower` 会调用 `hasNetherRobe`。需要下界召唤加成时，在对应条件下让 `hasNetherRobe()` 返回 `Boolean.TRUE` 即可。仅覆写 `hasUnholySet()` 不会改变这条判定。

In Goety 2.5.61.1, `SummonSpell.NetherPower` calls `hasNetherRobe`. Return `Boolean.TRUE` from `hasNetherRobe()` when the mob should gain this bonus. Overriding `hasUnholySet()` alone does not grant it.

<a id="goal"></a>
### 4. 自定义施法 AI / Custom casting AI

每个 Goal 都有独立的 `FocusCastSettings`。把基础示例的 `registerGoals()` 换成下例即可延长持续施法，其他参数保持默认。示例中的 `2` 是 Minecraft Goal 优先级。时间使用游戏刻，距离使用方块。

Each goal owns its own `FocusCastSettings`. Replace `registerGoals()` in the bag example with the following override to extend channeling while keeping other defaults. The first argument, `2`, is the Minecraft goal priority. Times are in game ticks and distances in blocks.

```java
@Override
protected void registerGoals() {
    super.registerGoals();
    goalSelector.addGoal(2, new FocusCastGoal(this, settings -> settings
            .channelTicks(240)
            .focusCooldown(100)
            .postCastCooldown(30)));
}
```

| 参数 / Option | 取值与默认行为 | Values and defaults |
| --- | --- | --- |
| `channelTicks(n)` | 持续施法默认 **150 刻**，可设任意正整数。有限发数的法术按发数、间隔和前摇计算时长，并使用该值作为上限。 | Continuous spells last **150 ticks** by default. Any positive length works. Limited bursts use their shot count, interval and warmup, capped at this value. |
| `castTicks(n)`, `releaseTick(n)` | 普通法术默认沿用 Goety 时长，最少 1 刻。释放刻从 1 开始，超过时长时取最后一刻。显式延长瞬发法术时也可指定出手时机。 | Non-charging spells use Goety's duration with a one-tick minimum. Release ticks start at 1 and clamp to the last tick. An extended instant spell can also have a custom release tick. |
| `chargeWarmup(n)`, `shotInterval(n)` | 沿用法术的前摇和逐发间隔。两者均可设为 0。前摇结束当刻开始累计间隔，每刻最多释放一次。 | Uses the spell's warmup and per-shot interval. Both accept zero. Interval counting starts on the last warmup tick, with at most one release per tick. |
| `maxShots(n)` | 正整数，默认不额外限次。达到上限后结束施法。目标失效或施法条件不满足也可提前结束。 | Positive shot limit. No extra limit by default. Invalid targets and failed conditions can end a cast earlier. |
| `focusCooldown(n)` | 从开始施法计时，同一物品类型共享。默认普通法术使用 Goety 默认冷却，蓄力类使用其两倍。显式值不再翻倍，0 关闭。 | Starts when casting begins and is shared by item type. Defaults to the spell cooldown, doubled for charging spells. An explicit value is used directly. Zero disables this delay. |
| `postCastCooldown(n)` | 从停止施法计时，对所有聚晶生效，默认 **20 刻**，0 关闭。两项冷却都结束后才能再次使用该聚晶。 | Applies to all foci from the end of a cast. Defaults to **20 ticks**. Zero disables this delay. Both timers must expire to reuse the same focus. |
| `range(min, max)`, `requiresLineOfSight(flag)`, `trackTarget(flag)` | 起手距离包含两端，默认 0 到无限远。默认起手检查视线，施法中转向目标。 | Inclusive start distance, from zero to infinity by default. Checks sight on start and faces the target while casting by default. |
| `flags(...)`, `staff(factory)` | 默认占用 `MOVE` 和 `LOOK`，空参数清除标记。工厂返回未装聚晶的法杖，默认黑暗魔杖。 | Defaults to `MOVE` and `LOOK`. An empty argument list clears the flags. Supply a wand with an empty focus slot. The default is a dark wand. |
| `particles(flag)`, `prepareSound(volume, pitch)` | 默认调用 `useParticle`，准备音量和音调均为 1。音量为 0 时静音，音调必须大于 0。法术内部自带的特效由法术控制。 | Calls `useParticle` by default. Preparation volume and pitch default to 1. Zero volume mutes the cue. Pitch must be positive. Spells control their own additional effects. |

例如上面的持续法术若施满 240 刻，100 刻的聚晶冷却已在施法期间结束，停手后只需等待 30 刻。要按聚晶动态修改规则，可以继承 Goal。覆写方法返回的值优先，调用 `super` 可读取已有配置。下例优先使用第一个可用槽，并将连发限制在三次以内。

In this example the 100-tick focus cooldown expires during a full 240-tick channel. Only the 30-tick global delay remains afterwards. For per-spell rules, subclass the goal. Overrides take precedence and can call `super` to read the configured behavior. This example selects the first eligible slot and limits a burst to three shots.

```java
import com.k1sak1.goetyfocusspellcaster.api.FocusCaster;
import com.k1sak1.goetyfocusspellcaster.goal.FocusCastGoal;
import java.util.List;

public final class BurstGoal extends FocusCastGoal {
    public BurstGoal(FocusCaster caster) {
        super(caster, settings -> settings.range(3, 18).channelTicks(60)
                .chargeWarmup(8).shotInterval(4).maxShots(3)
                .focusCooldown(80).postCastCooldown(40));
    }

    @Override protected int selectSlot(List<Integer> ready) { return ready.get(0); }
}
```

| 可覆写方法 / Hook | 默认行为与用途 | Default and purpose |
| --- | --- | --- |
| `isFocusCastingEnabled`, `isFocusCastBlocked`, `isFocusAllowed` | 在实体上定义开关、冲突动作和聚晶白名单。 | Entity-level switch, conflicting actions and focus filter. |
| `hasTarget`, `canStartCasting`, `minRange`, `maxRange`, `requiresLineOfSight` | 存活目标，初始需要视线，默认不限制距离。 | Live target, sight required on start, unrestricted range. |
| `canUseFocus`, `selectSlot` | 校验聚晶冷却、召唤限制和法术条件。候选列表只读，返回实际槽位编号或负值跳过。 | Checks cooldown, summon restrictions and spell conditions. Return a slot ID from the read-only candidate list, or a negative value to skip. |
| `staff`, `stats(boolean stopping)` | 默认使用黑暗魔杖和 Goety 属性，可按学派或阶段修改。 | Defaults to a dark wand and Goety stats. Adjust by school or stage. |
| `castDuration`, `releaseTick` | 普通法术默认在倒数第二刻出手，瞬发在首刻。自定义释放刻不能超过总时长。 | Timed spells fire on the penultimate tick and instant spells on the first. Keep the release within the duration. |
| `chargeWarmup`, `shotInterval`, `maxShots`, `maxChannelTicks` | 默认沿用蓄力法术的前摇和间隔。默认引导上限 150 刻，未额外限制次数。 | Uses the charging spell’s warmup and interval. Default cap of 150 ticks with no extra shot limit. |
| `focusCooldown`, `postCastCooldown` | 开始时设置同类聚晶冷却，结束时设置公共冷却，默认 20 刻。 | Item cooldown starts on cast. Global cooldown starts on stop and defaults to 20 ticks. |
| `canContinueCasting`, `lookAtTarget`, `playPrepareSound` | 默认持续校验法术条件，面向目标并在开始时播放准备音效。 | Rechecks conditions, faces the target and plays the preparation sound on start. |
| `onCastStart`, `onRelease`, `onCastStop`, `tickCast` | 控制动画与每次出手。完全接管每刻逻辑时避免重复调用默认施法。 | Trigger animation and per-shot events. If replacing the tick logic, avoid invoking a spell twice. |

具体法术可能要求玩家、资源或特定环境，请过滤不适合的聚晶。需要同步动画时，在 `setFocusCasting(boolean)` 与 `setCurrentSpellName(String)` 中写入自己的 `SynchedEntityData`。虚拟法杖和计时器属于运行时状态。如果生物覆写 `getUseItem()` 等方法且绕过父类，请自行返回施法中的虚拟法杖与剩余时间。

Some spells require a player, resources or environmental conditions. Filter them for your mob. For client animation, connect `setFocusCasting(boolean)` and `setCurrentSpellName(String)` to your own `SynchedEntityData`. The virtual wand and timers are runtime state. Mobs that bypass superclass item-use methods must return their active virtual wand and remaining ticks themselves.

<a id="animation"></a>
### 5. 动画命中帧 / Animation impact frames

下例可作为 `BagMage` 的子类。由服务端动作控制器调用，假设目标和聚晶已通过校验。退出动作的所有路径都需要调用 `finishCast`。

This subclass of `BagMage` expects a validated target and focus. Call it from the server action controller and run `finishCast` on every exit path.

```java
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.WandUtil;
import com.k1sak1.goetyfocusspellcaster.api.FocusCast;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class AnimatedMage extends BagMage {
    private FocusCast cast;
    private SpellStat stats;

    protected AnimatedMage(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override public boolean isFocusCastingEnabled() { return false; }

    public void beginCast(ISpell spell, ItemStack focus, int duration) {
        finishCast();
        ItemStack wand = FocusCast.buildWand(new ItemStack(ModItems.NECRO_STAFF.get()), focus);
        getSpellData().beginCast(wand, duration);
        stats = WandUtil.getStats(this, spell);
        cast = new FocusCast(this, spell, focus.copy(), wand);
    }

    public void channelTick(boolean impactFrame) {
        if (cast == null) return;
        cast.use(stats);
        if (impactFrame) cast.fire(stats);
        getSpellData().setRemaining(getSpellData().spellUseTimeRemaining - 1);
        if (getSpellData().castingTime == 0) finishCast();
    }

    public void finishCast() {
        if (cast != null) {
            cast.stop(stats);
            cast = null;
            getSpellData().clearCast();
        }
    }
}
```

手动施法时，朝向、前摇、粒子、音效、释放次数和冷却由动作控制器负责。每次施法只使用一种驱动方式。`FocusCast.tick` 会自动调用 `use` 和 `fire`，同一刻再手动调用会重复结算。

For manual casts, handle facing, windup, particles, sound, shot count and cooldowns in the controller. Use a single driver per cast. `FocusCast.tick` automatically runs `use` and `fire` when due. Calling them manually in the same tick can duplicate the spell.

<a id="build"></a>
## 从源码构建 / Build from source

仓库只提供 `src/`、`LICENSE` 和 `README.md`。使用 Forge 1.20.1-47.3.22 MDK 和 JDK 17 创建工程，保留 MDK 的 Gradle 8.8 wrapper 与插件仓库配置。用本仓库的 `src/` 替换示例代码，在项目根目录放置 `LICENSE`，将 Goety 放入 `libs/goety-2.5.61.1.jar`。在 `gradle.properties` 设置下列属性，并使用所示的 `build.gradle`。

This source distribution contains `src/`, `LICENSE` and `README.md`. Start with the Forge 1.20.1-47.3.22 MDK and JDK 17. Keep the Gradle 8.8 wrapper and plugin repositories. Replace the example sources with this repository's `src/`, copy `LICENSE` into the project root and place Goety at `libs/goety-2.5.61.1.jar`. Set the following properties in `gradle.properties` and use the supplied `build.gradle` below.

```properties
org.gradle.jvmargs=-Xmx3G
org.gradle.daemon=false
mod_version=26.12
minecraft_version=1.20.1
forge_version=47.3.22
goety_version=2.5.61.1
curios_version=5.14.1+1.20.1
```

```groovy
plugins {
    id 'java-library'
    id 'maven-publish'
    id 'net.minecraftforge.gradle' version '[6.0,6.2)'
    id 'org.spongepowered.mixin' version '0.7.+'
}

group = 'com.k1sak1'
version = mod_version
base.archivesName = 'goetyfocusspellcaster'
java.toolchain.languageVersion = JavaLanguageVersion.of(17)

minecraft {
    mappings channel: 'official', version: minecraft_version
    copyIdeResources = true
    runs {
        configureEach {
            workingDirectory project.file('run')
            mods {
                goetyfocusspellcaster { source sourceSets.main }
            }
        }
        client {}
        server { args '--nogui' }
        gameTestServer {
            property 'forge.enabledGameTestNamespaces', 'goetyfocusspellcaster'
        }
    }
}

mixin {
    add sourceSets.main, 'goetyfocusspellcaster.refmap.json'
    config 'goetyfocusspellcaster.mixins.json'
}

repositories {
    flatDir { dir 'libs' }
    maven { url = 'https://maven.theillusivec4.top/' }
    maven { url = 'https://repo.spongepowered.org/maven' }
}

dependencies {
    minecraft "net.minecraftforge:forge:${minecraft_version}-${forge_version}"
    implementation fg.deobf("libs:goety-${goety_version}:${minecraft_version}")
    implementation fg.deobf("top.theillusivec4.curios:curios-forge:${curios_version}")
    annotationProcessor 'org.spongepowered:mixin:0.8.5:processor'
}

tasks.withType(JavaCompile).configureEach {
    options.encoding = 'UTF-8'
}

tasks.named('jar', Jar) {
    manifest.attributes('Implementation-Version': project.version, 'MixinConfigs': 'goetyfocusspellcaster.mixins.json')
    from 'LICENSE'
    finalizedBy 'reobfJar'
}

publishing {
    publications {
        mavenJava(MavenPublication) {
            artifactId = 'goetyfocusspellcaster'
            artifact jar
        }
    }
    repositories { maven { url = layout.buildDirectory.dir('repo') } }
}
```

```sh
./gradlew build
```

Windows 使用 `gradlew.bat build`。产物位于 `build/libs/goetyfocusspellcaster-26.12.jar`。使用 `runClient` 检查开发环境。检查发行包时，确认清单包含 `MixinConfigs`、版本号和 `goetyfocusspellcaster.refmap.json` 对应的文件。

On Windows, run `gradlew.bat build`. The output is `build/libs/goetyfocusspellcaster-26.12.jar`. Use `runClient` for development. Verify that the release Jar has the version and `MixinConfigs` in its manifest and contains `goetyfocusspellcaster.refmap.json`.

## 迁移与排查 / Migration and troubleshooting

| 现象 / Symptom | 检查项 / What to check |
| --- | --- |
| 生物不施法 / Idle caster | 检查存活目标、视线、槽位、学派过滤、施法条件与计时器更新。 / Check live target, sight, active slots, filter, spell conditions and timer updates. |
| 属性没有生效 / Missing stats | 施法期间检查 `WandUtil.findWand(mob)`、`getUseItem()`、聚晶 NBT 与法杖类型。 / Inspect wand lookup, active item, focus NBT and staff type during the cast. |
| 判定未生效 / Missing override | 确认实体实现了施法接口，返回类型是 `Boolean`，并区分单件、整套和中立判定。 / Verify the caster interface, boxed return type and the exact piece, set or neutrality check. |
| 内置包无法加载 / Embedded library missing | 检查外层 `META-INF/jarjar/metadata.json` 的坐标、版本和嵌套路径。 / Check coordinates, version range and nested path in the outer metadata. |

GoetyAwaken 保留原有 `SorcererSpellCaster` 和 `FocusBagHolder` 接口并转接到本库。巫师专用的加权法术表、等级、配置编辑器及其同步仍归 GoetyAwaken 管理。原有实体、菜单 ID、`config/goetyawaken/sorcerer_spells.toml` 和聚晶袋 NBT 键保持不变。独立附属直接依赖本库即可。

GoetyAwaken keeps its original `SorcererSpellCaster` and `FocusBagHolder` interfaces as bridges. Sorcerer-specific spell lists, weights, levels, configuration and sync remain in GoetyAwaken. Existing entity and menu IDs, the `config/goetyawaken/sorcerer_spells.toml` path and bag NBT keys remain unchanged. Independent add-ons can depend directly on this library.

## 许可证 / License

本项目按 [MIT](LICENSE) 授权。Minecraft、Forge、Goety 和 Curios 各自遵循其原有许可。

This project uses the [MIT license](LICENSE). Minecraft, Forge, Goety and Curios retain their respective licenses.
