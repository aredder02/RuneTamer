package com.runetamer.data;

import com.runetamer.model.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

public final class ShopRegistry
{
	@RequiredArgsConstructor
	public static class ShopStock
	{
		@Getter
		private final String shopName;
		@Getter
		private final List<BallTier> balls;
		@Getter
		private final List<String> itemIds;
	}

	private static final Map<ShopKind, ShopStock> STOCK = new EnumMap<>(ShopKind.class);
	private static final Map<String, ShopStock> SHOPS_BY_NPC = new HashMap<>();
	private static final List<ServiceNpc> SHOPKEEPERS = new ArrayList<>();

	static
	{
		for (String[] row : TsvResource.read("shop_stock.tsv"))
		{
			ShopKind kind = ShopKind.valueOf(row[0]);
			STOCK.put(kind, new ShopStock(kind.getDisplayName(),
				TsvResource.list(row[1]).stream().map(BallTier::valueOf).collect(Collectors.toList()), TsvResource.list(row[2])));
		}
		loadShopkeepers();
	}

	/**
	 * Loads which OSRS shopkeeper runs which kind of shop.
	 */
	private static void loadShopkeepers()
	{
		for (String[] row : TsvResource.read("shops.tsv"))
		{
			ShopStock shop = STOCK.get(ShopKind.valueOf(row[1]));
			SHOPS_BY_NPC.put(row[0].toLowerCase(Locale.ROOT), shop);
			SHOPKEEPERS.add(new ServiceNpc(row[0], shop.getShopName(), row[2]));
		}
	}

	private ShopRegistry()
	{
	}

	public static ShopStock matchNpc(String npcName)
	{
		return npcName == null ? null : SHOPS_BY_NPC.get(npcName.trim().toLowerCase(Locale.ROOT));
	}

	public static List<ServiceNpc> getShopkeepers()
	{
		return Collections.unmodifiableList(SHOPKEEPERS);
	}

	public static Collection<ShopStock> all()
	{
		return STOCK.values();
	}
}
