package com.example.data

import com.example.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val reviewDao: ReviewDao,
    private val cartDao: CartDao,
    private val wishlistDao: WishlistDao,
    private val orderDao: OrderDao
) {
    val elenaArtisan = Artisan(
        id = "artisan_1",
        name = "Elena Rostova",
        title = "Master Ceramicist & Studio Potter",
        location = "Asheville, North Carolina",
        bio = "Hand-throwing functional stoneware clay vessels inspired by Appalachian natural textures.",
        avatarRes = R.drawable.img_artisan_avatar_1785985338965,
        memberSince = "2019",
        rating = 4.9f,
        totalSales = 1420,
        craftSpecialty = "Speckled Stoneware & Reactive Glazes",
        story = "I started throwing clay on my grandmother's kick wheel 15 years ago. Every mug and bowl is individually shaped on the wheel using locally mined clay, bisqued at 1900°F, and hand-glazed with non-toxic, lead-free earth mineral pigments.",
        badges = listOf("Master Potter", "100% Lead-Free", "Zero Waste Kiln")
    )

    val marcusArtisan = Artisan(
        id = "artisan_2",
        name = "Marcus Vance",
        title = "Heritage Leather Artisan",
        location = "Portland, Oregon",
        bio = "Hand-stitching vegetable-tanned leather goods designed to last a lifetime and age with rich patina.",
        avatarRes = R.drawable.img_leather_wallet_1785985323639,
        memberSince = "2020",
        rating = 4.95f,
        totalSales = 980,
        craftSpecialty = "Full-Grain Saddle Stitching",
        story = "Inspired by traditional saddlemaking techniques, I hand-cut full grain hide leather and stitch using wax-impregnated linen thread. No sewing machines are ever used — saddle stitching creates unbreakable lock stitches.",
        badges = listOf("Hand-Stitched", "Vegetable-Tanned", "Lifetime Repair Guarantee")
    )

    val mateoArtisan = Artisan(
        id = "artisan_3",
        name = "Mateo Silva",
        title = "Sustainable Wood Craftsman",
        location = "Santa Cruz, California",
        bio = "Turning reclaimed timber and fallen hardwoods into sculptural kitchenware.",
        avatarRes = R.drawable.img_hero_banner_1785985290533,
        memberSince = "2021",
        rating = 4.88f,
        totalSales = 640,
        craftSpecialty = "Hand-lathed Wood Bowls & Boards",
        story = "Each wooden bowl reveals the organic story of the tree — gnarled grains, natural burls, and rich annual rings. Finished strictly with food-safe organic walnut oil and beeswax.",
        badges = listOf("Reclaimed Hardwood", "Food Safe Finish", "Trees Planted Initiative")
    )

    val claraArtisan = Artisan(
        id = "artisan_4",
        name = "Clara Mendez",
        title = "Textile Weaver & Fiber Artist",
        location = "Taos, New Mexico",
        bio = "Hand-weaving cozy throws and tapestries on historic wooden floor looms.",
        avatarRes = R.drawable.img_pottery_mug_1785985310441,
        memberSince = "2018",
        rating = 4.92f,
        totalSales = 810,
        craftSpecialty = "Alpaca Wool & Natural Dyes",
        story = "Weaving is my meditation. Using ethically sourced Peruvian alpaca wool dyed with madder root, indigo, and marigold flowers, each throw takes up to 18 hours of loom work.",
        badges = listOf("Ethical Alpaca", "Natural Plant Dyes", "Hand Loomed")
    )

    val sampleProducts = listOf(
        Product(
            id = "prod_1",
            title = "Speckled Rustic Stoneware Mug",
            subtitle = "Hand-thrown 14oz Mug with Matte Dune Glaze",
            price = 38.00,
            originalPrice = 45.00,
            rating = 4.9f,
            reviewCount = 84,
            category = ProductCategory.CERAMICS,
            artisan = elenaArtisan,
            description = "A perfectly balanced, cozy stoneware coffee mug hand-thrown on the potter's wheel. Features a comfortable wide thumb-rest handle and a hand-dipped reactive glaze with natural iron specks. Microwave and dishwasher safe.",
            materials = listOf("Appalachian Clay", "Mineral Reactive Glaze", "Iron Oxide"),
            dimensions = "3.8\" H x 3.5\" Diameter (14 oz capacity)",
            imageRes = R.drawable.img_pottery_mug_1785985310441,
            galleryImages = listOf(R.drawable.img_pottery_mug_1785985310441, R.drawable.img_hero_banner_1785985290533),
            isEcoFriendly = true,
            isCustomizable = true,
            inStockCount = 6,
            craftTimeDays = 2
        ),
        Product(
            id = "prod_2",
            title = "Saddle-Stitched Heritage Leather Wallet",
            subtitle = "Full-Grain Vegetable Tanned Bi-Fold",
            price = 68.00,
            originalPrice = 75.00,
            rating = 5.0f,
            reviewCount = 112,
            category = ProductCategory.LEATHER,
            artisan = marcusArtisan,
            description = "Slim yet spacious bi-fold wallet meticulously hand-cut and saddle-stitched. Features 6 card slots, a cash compartment, and burnished beeswax edges. Will develop a rich vintage patina over years of daily use.",
            materials = listOf("3.5oz Tuscan Vegetable Tanned Leather", "Waxed Linen Thread", "Natural Beeswax"),
            dimensions = "4.25\" x 3.25\" folded",
            imageRes = R.drawable.img_leather_wallet_1785985323639,
            galleryImages = listOf(R.drawable.img_leather_wallet_1785985323639, R.drawable.img_hero_banner_1785985290533),
            isEcoFriendly = true,
            isCustomizable = true,
            inStockCount = 12,
            craftTimeDays = 3
        ),
        Product(
            id = "prod_3",
            title = "Hand-Lathed Live Edge Teak Bowl",
            subtitle = "Sculptural Reclaimed Hardwood Salad Bowl",
            price = 92.00,
            originalPrice = 110.00,
            rating = 4.85f,
            reviewCount = 42,
            category = ProductCategory.WOODWORK,
            artisan = mateoArtisan,
            description = "Carved from salvaged teak root with striking grain contrast. Each bowl is unique with subtle variations in texture and figure. Sealed with organic walnut oil and beeswax, ready for dining serving or table centerpiece display.",
            materials = listOf("Reclaimed Teak Hardwood", "Organic Walnut Oil", "Raw Beeswax"),
            dimensions = "11\" Diameter x 4.5\" Depth",
            imageRes = R.drawable.img_hero_banner_1785985290533,
            galleryImages = listOf(R.drawable.img_hero_banner_1785985290533),
            isEcoFriendly = true,
            isCustomizable = false,
            inStockCount = 3,
            craftTimeDays = 5
        ),
        Product(
            id = "prod_4",
            title = "Hand-Woven Royal Alpaca Throw Blanket",
            subtitle = "Soft Earth-Tone Loomed Alpaca Wool",
            price = 145.00,
            originalPrice = 165.00,
            rating = 4.95f,
            reviewCount = 67,
            category = ProductCategory.FIBER_ART,
            artisan = claraArtisan,
            description = "Sumptuously soft throw hand-loomed from 100% Peruvian royal alpaca fiber. Hypoallergenic, breathable, and exceptionally warm. Finished with 4-inch hand-twisted fringe tassels.",
            materials = listOf("100% Royal Alpaca Fiber", "Plant-based Madder Glaze Dyes"),
            dimensions = "50\" W x 70\" L (plus fringe)",
            imageRes = R.drawable.img_hero_banner_1785985290533,
            galleryImages = listOf(R.drawable.img_hero_banner_1785985290533),
            isEcoFriendly = true,
            isCustomizable = false,
            inStockCount = 5,
            craftTimeDays = 4
        ),
        Product(
            id = "prod_5",
            title = "Raw Crystal Wire-Wrapped Silver Pendant",
            subtitle = "Handcrafted Sterling Silver & Natural Quartz",
            price = 54.00,
            rating = 4.88f,
            reviewCount = 38,
            category = ProductCategory.JEWELRY,
            artisan = elenaArtisan,
            description = "Natural unpolished clear quartz crystal wrapped in oxidized sterling silver wire cage. Suspended on an 18-inch sterling silver box chain.",
            materials = listOf("Natural Clear Quartz Crystal", ".925 Sterling Silver Wire", "Sterling Chain"),
            dimensions = "1.5\" Pendant Height on 18\" Chain",
            imageRes = R.drawable.img_pottery_mug_1785985310441,
            galleryImages = listOf(R.drawable.img_pottery_mug_1785985310441),
            isEcoFriendly = true,
            isCustomizable = true,
            inStockCount = 9,
            craftTimeDays = 2
        ),
        Product(
            id = "prod_6",
            title = "Botanical Macrame Wall Tapestry",
            subtitle = "Cotton Cord & Driftwood Fiber Sculpture",
            price = 78.00,
            originalPrice = 88.00,
            rating = 4.9f,
            reviewCount = 51,
            category = ProductCategory.HOME_DECOR,
            artisan = claraArtisan,
            description = "Hand-knotted macrame wall hanging composed of 100% recycled unbleached cotton rope attached to weathered coastal driftwood. Adds organic bohemian texture to any room.",
            materials = listOf("Recycled Cotton Rope", "Natural Coastal Driftwood"),
            dimensions = "22\" Width x 36\" Length",
            imageRes = R.drawable.img_hero_banner_1785985290533,
            galleryImages = listOf(R.drawable.img_hero_banner_1785985290533),
            isEcoFriendly = true,
            isCustomizable = true,
            inStockCount = 4,
            craftTimeDays = 3
        )
    )

    fun getProducts(): Flow<List<Product>> = flow {
        emit(sampleProducts)
    }

    fun getProductById(id: String): Product? {
        return sampleProducts.find { it.id == id }
    }

    // Prepopulate initial reviews if Room DB is empty for a product
    suspend fun initDefaultReviewsIfNeeded(productId: String) {
        val count = reviewDao.getReviewCount(productId)
        if (count == 0) {
            val defaultList = when (productId) {
                "prod_1" -> listOf(
                    ReviewEntity(
                        productId = "prod_1",
                        userName = "Sarah Jenkins",
                        rating = 5,
                        date = "3 days ago",
                        title = "My absolute favorite coffee mug!",
                        content = "The weight in hand is perfect and the speckled glaze looks even better in person than the photos. You can really feel the artisan care that went into throwing this.",
                        craftTags = "Sturdy,Comfortable Grip,Beautiful Glaze",
                        isVerifiedPurchase = true,
                        helpfulCount = 14
                    ),
                    ReviewEntity(
                        productId = "prod_1",
                        userName = "David Miller",
                        rating = 5,
                        date = "1 week ago",
                        title = "Incredible craft quality",
                        content = "Bought two as an anniversary gift. Shipping was fast and wrapped in eco-friendly protective paper with a hand-written thank you note from Elena. Highly recommend!",
                        craftTags = "Eco Packaging,Handmade Quality,Fast Shipping",
                        isVerifiedPurchase = true,
                        helpfulCount = 8
                    )
                )
                "prod_2" -> listOf(
                    ReviewEntity(
                        productId = "prod_2",
                        userName = "Alex Thorne",
                        rating = 5,
                        date = "2 days ago",
                        title = "Flawless stitching and premium leather",
                        content = "The saddle stitching is incredibly tight and straight. Smells wonderful and fits 6 cards comfortably without feeling bulky. Marcus is a master leatherworker.",
                        craftTags = "Hand-Stitched,Rich Patina,Compact",
                        isVerifiedPurchase = true,
                        helpfulCount = 21
                    )
                )
                else -> listOf(
                    ReviewEntity(
                        productId = productId,
                        userName = "Hannah Rose",
                        rating = 5,
                        date = "5 days ago",
                        title = "Exceeded all expectations!",
                        content = "Truly one-of-a-kind craft. It arrived beautifully packaged and brings so much warmth to my home.",
                        craftTags = "One-of-a-Kind,Artisan Crafted",
                        isVerifiedPurchase = true,
                        helpfulCount = 5
                    )
                )
            }
            defaultList.forEach { reviewDao.insertReview(it) }
        }
    }

    // Reviews flow for product
    fun getReviewsForProduct(productId: String): Flow<List<ReviewEntity>> {
        return reviewDao.getReviewsForProduct(productId)
    }

    suspend fun addReview(review: ReviewEntity) {
        reviewDao.insertReview(review)
    }

    // Cart operations
    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItems()

    suspend fun addToCart(product: Product, quantity: Int = 1, notes: String = "") {
        cartDao.insertOrUpdateItem(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                price = product.price,
                imageRes = product.imageRes,
                artisanName = product.artisan.name,
                quantity = quantity,
                customizationNotes = notes
            )
        )
    }

    suspend fun updateCartQuantity(productId: String, newQty: Int) {
        if (newQty <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.updateQuantity(productId, newQty)
        }
    }

    suspend fun removeFromCart(productId: String) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // Wishlist operations
    val wishlist: Flow<List<WishlistEntity>> = wishlistDao.getWishlist()

    fun isWishlisted(productId: String): Flow<Boolean> = wishlistDao.isWishlisted(productId)

    suspend fun toggleWishlist(productId: String, current: Boolean) {
        if (current) {
            wishlistDao.removeFromWishlist(productId)
        } else {
            wishlistDao.addToWishlist(WishlistEntity(productId))
        }
    }

    // Order operations
    val orders: Flow<List<OrderEntity>> = orderDao.getAllOrders()

    suspend fun placeOrder(order: OrderEntity) {
        orderDao.insertOrder(order)
        clearCart()
    }
}
