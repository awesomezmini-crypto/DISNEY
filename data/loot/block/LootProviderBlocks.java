package org.astemir.api.data.loot.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder;
import net.minecraft.data.loot.BlockLoot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.registries.DeferredRegister;
import org.astemir.api.data.loot.ILootProvider;

public class LootProviderBlocks extends BlockLoot implements ILootProvider<Block> {
   private List<BlockDrop> blocksDrops = new ArrayList();
   private DeferredRegister<Block> registry;

   public LootProviderBlocks(DeferredRegister<Block> registry) {
      this.registry = registry;
   }

   public void addLoot() {
      for(BlockDrop blocksDrop : this.blocksDrops) {
         Block block = blocksDrop.getBlock();
         switch (blocksDrop.getType()) {
            case SELF:
               this.m_124288_(block);
               break;
            case SILK_TOUCH:
               this.m_124272_(block);
               break;
            case OTHER_BLOCK:
               this.m_124147_(block, blocksDrop.getDrop("other"));
               break;
            case OTHER_BLOCK_SILK_TOUCH:
               this.m_124154_(block, (Block)blocksDrop.getDrop("other"));
               break;
            case ORE:
               this.oreDrops(block, (Item)blocksDrop.getDrop("other"), blocksDrop.getCount().m_142739_(), blocksDrop.getCount().m_142737_());
               break;
            case FLOWER_POT:
               this.m_124252_(block);
               break;
            case SLAB:
               this.m_124165_(block, m_124290_(block));
               break;
            case DOOR:
               this.m_124165_(block, m_124137_(block));
               break;
            case ITEM:
               this.m_124165_(block, m_176039_(blocksDrop.getDrop("item"), UniformGenerator.m_165780_((float)blocksDrop.getCount().m_142739_(), (float)blocksDrop.getCount().m_142737_())));
               break;
            case CROPS:
               this.cropDrops(block, ((CropsDrop)blocksDrop).getCrops().m_5456_(), ((CropsDrop)blocksDrop).getSeeds().m_5456_(), ((CropsDrop)blocksDrop).getMinAge(), ((CropsDrop)blocksDrop).getAgeProperty());
               break;
            case LEAVES:
               this.m_124165_(block, m_124157_(block, (Block)blocksDrop.getDrop("other"), new float[]{0.05F, 0.0625F, 0.083333336F, 0.1F}));
               break;
            case STEM:
               this.m_124165_(block, m_124254_(block, blocksDrop.getDrop("other").m_5456_()));
               break;
            case SHEARS:
               this.m_124165_(block, m_124286_(block.m_5456_()));
               break;
            case OTHER_SHEARS:
               this.m_124165_(block, m_124286_(blocksDrop.getDrop("other")));
               break;
            case GRASS_BLOCK:
               this.m_124165_(block, m_124257_(block, blocksDrop.getDrop("other")));
               break;
            case EMPTY:
               this.m_124165_(block, m_124125_());
               break;
            case CUSTOM:
               this.m_124165_(block, blocksDrop.customBuild(this));
         }
      }

   }

   public void addDrop(BlockDrop drop) {
      this.blocksDrops.add(drop);
   }

   public BlockDrop createDropSelf(Block block) {
      return new BlockDrop(block, BlockDropType.SELF);
   }

   public BlockDrop createCustom(Block block) {
      return new BlockDrop(block, BlockDropType.CUSTOM);
   }

   public BlockDrop createDropOther(Block block, ItemLike other) {
      return (new BlockDrop(block, BlockDropType.OTHER_BLOCK)).otherDrop("other", other);
   }

   public BlockDrop createDropSlab(Block block) {
      return new BlockDrop(block, BlockDropType.SLAB);
   }

   public BlockDrop createDropDoor(Block block) {
      return new BlockDrop(block, BlockDropType.DOOR);
   }

   public BlockDrop createDropSilkTouch(Block block) {
      return new BlockDrop(block, BlockDropType.SILK_TOUCH);
   }

   public BlockDrop createDropSilkTouchOther(Block block, ItemLike other) {
      return (new BlockDrop(block, BlockDropType.OTHER_BLOCK_SILK_TOUCH)).otherDrop("other", other);
   }

   public BlockDrop createDropOre(Block block, ItemLike drop) {
      return (new BlockDrop(block, BlockDropType.ORE)).otherDrop("other", drop);
   }

   public BlockDrop createDropOtherShears(Block block, ItemLike other) {
      return (new BlockDrop(block, BlockDropType.OTHER_SHEARS)).otherDrop("other", other);
   }

   public BlockDrop createDropLeaves(Block block, Block sapling) {
      return (new BlockDrop(block, BlockDropType.LEAVES)).otherDrop("other", sapling);
   }

   protected void oreDrops(Block block, Item drop, int minCount, int maxCount) {
      this.m_124165_(block, m_124168_(block, (LootPoolEntryContainer.Builder)m_236221_(block, LootItem.m_79579_(drop).m_79078_(SetItemCountFunction.m_165412_(UniformGenerator.m_165780_((float)minCount, (float)maxCount))).m_79078_(ApplyBonusCount.m_79915_(Enchantments.f_44987_)))));
   }

   protected void cropDrops(Block block, Item drop, Item seeds, int minAge, IntegerProperty property) {
      LootItemCondition.Builder conditionBuilder = LootItemBlockStatePropertyCondition.m_81769_(block).m_81784_(Builder.m_67693_().m_67694_(property, minAge));
      this.m_124165_(block, m_124142_(block, drop, seeds, conditionBuilder));
   }

   protected void addTables() {
      this.addLoot();
   }

   protected Iterable<Block> getKnownBlocks() {
      return this.getKnown();
   }

   public DeferredRegister<Block> getRegistry() {
      return this.registry;
   }
}
