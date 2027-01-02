package com.kindred.dating.data

import com.kindred.dating.R
import com.kindred.dating.model.ChatMessage
import com.kindred.dating.model.DatingProfile
import com.kindred.dating.model.MatchRecord
import com.kindred.dating.model.PromptAnswer

object SampleData {

    val allInterests: List<String> = listOf(
        "Coffee", "Travel", "Photography", "Running", "Live Music", "Cooking",
        "Design", "Books", "Hiking", "Cinema", "Vinyl", "Beaches",
        "Yoga", "Street Food", "Cycling", "Museums", "Baking", "Dogs"
    )

    val lookingForOptions: List<String> = listOf(
        "All",
        "Long-term relationship",
        "Something casual",
        "Still figuring it out",
        "New friends & dating"
    )

    val profiles: List<DatingProfile> = listOf(
        DatingProfile(
            id = "ananya",
            name = "Ananya",
            age = 26,
            city = "Indiranagar, Bengaluru",
            distanceKm = 3,
            occupation = "Product Designer",
            company = "Atelier Labs",
            education = "NID Ahmedabad",
            heightCm = 165,
            lookingFor = "Long-term relationship",
            bio = "Collecting pour-over spots, half-finished sketchbooks, and playlists for rainy evenings. Bonus points if you know where the best masala dosa is.",
            interests = listOf("Coffee", "Design", "Travel", "Live Music", "Museums"),
            prompts = listOf(
                PromptAnswer("A Sunday well spent looks like...", "Slow morning filter coffee, a flea market walk, and cooking Thai green curry from scratch."),
                PromptAnswer("I'm overly competitive about...", "Mario Kart and finding the quietest corner table in any busy cafe."),
                PromptAnswer("Let's debate this topic...", "Filter kaapi vs. cold brew — and yes, I have strong feelings.")
            ),
            primaryPhotoRes = R.drawable.profile_ananya,
            photoTaglines = listOf(
                "Morning ritual at Third Wave",
                "Favorite corner table light",
                "Weekend gallery hopping"
            ),
            photoAccentHexes = listOf(0xFFE84A5F, 0xFF8C5A3C, 0xFF476A6F),
            isVerified = true,
            isOnline = true,
            compatibility = 96,
            likesYou = true
        ),
        DatingProfile(
            id = "meera",
            name = "Meera",
            age = 25,
            city = "Koregaon Park, Pune",
            distanceKm = 6,
            occupation = "Indie Musician & Barista",
            company = "ToneCraft Studio",
            education = "Fergusson College",
            heightCm = 162,
            lookingFor = "Long-term relationship",
            bio = "Usually found crate-digging for old vinyl, writing lyrics on napkins, or adopting another plant I definitely have space for.",
            interests = listOf("Vinyl", "Live Music", "Coffee", "Cinema", "Books"),
            prompts = listOf(
                PromptAnswer("The quickest way to my heart...", "Sharing a song you've had on repeat all week and telling me why."),
                PromptAnswer("Two truths and a lie...", "I opened for an indie band, I can juggle, I hate late-night drives."),
                PromptAnswer("My ideal first date...", "Coffee + record shopping, then arguing about movie endings over gelato.")
            ),
            primaryPhotoRes = R.drawable.profile_meera,
            photoTaglines = listOf(
                "Crate-digging Sunday",
                "Plant mom energy",
                "Warm acoustic nights"
            ),
            photoAccentHexes = listOf(0xFFC25B3A, 0xFF5D7355, 0xFF6B4C7A),
            isVerified = true,
            isOnline = true,
            compatibility = 93,
            likesYou = true
        ),
        DatingProfile(
            id = "diya",
            name = "Diya",
            age = 27,
            city = "Fort Kochi, Kochi",
            distanceKm = 9,
            occupation = "Marine Biologist",
            company = "Coral Reef Initiative",
            education = "IISER Thiruvananthapuram",
            heightCm = 168,
            lookingFor = "New friends & dating",
            bio = "Saltwater, sunset ferries, and overly enthusiastic fish facts. Looking for someone curious who enjoys slow travel and spontaneous detours.",
            interests = listOf("Beaches", "Travel", "Photography", "Hiking", "Street Food"),
            prompts = listOf(
                PromptAnswer("Best travel story...", "Missed the last ferry on an island and ended up sharing Maggi with fishermen under a meteor shower."),
                PromptAnswer("Green flag I look for...", "You tip well, laugh easily, and actually put your phone down at dinner."),
                PromptAnswer("Don't hate me if I...", "Drag you out at 5:30 AM for a sunrise beach walk.")
            ),
            primaryPhotoRes = R.drawable.profile_diya,
            photoTaglines = listOf(
                "Coastal breeze kind of day",
                "Chasing golden hour tides",
                "Island fieldwork break"
            ),
            photoAccentHexes = listOf(0xFF2D8CF0, 0xFFE84A5F, 0xFF2BB673),
            isVerified = true,
            isOnline = false,
            compatibility = 91,
            likesYou = true
        ),
        DatingProfile(
            id = "kabir",
            name = "Kabir",
            age = 29,
            city = "Hauz Khas, New Delhi",
            distanceKm = 12,
            occupation = "Chef & Photographer",
            company = "Saffron Table",
            education = "IHM Pusa",
            heightCm = 181,
            lookingFor = "Long-term relationship",
            bio = "Shooting 35mm film by day and testing handmade pasta recipes by night. Tell me your comfort meal and I'll try to outdo it.",
            interests = listOf("Cooking", "Photography", "Cinema", "Street Food", "Dogs"),
            prompts = listOf(
                PromptAnswer("Together we could...", "Cook an ambitious Sunday dinner, blast soul music, and ignore the dishes till Monday."),
                PromptAnswer("Unusual skill...", "I can guess a spice blend just by walking past a kitchen."),
                PromptAnswer("My love language is...", "Making you a playlist and saving you the crispest corner of the dosa.")
            ),
            primaryPhotoRes = R.drawable.profile_kabir,
            photoTaglines = listOf(
                "Rooftop golden light",
                "Always carrying 35mm film",
                "After-service terrace calm"
            ),
            photoAccentHexes = listOf(0xFF3E4E6E, 0xFFD99543, 0xFF7A4448),
            isVerified = true,
            isOnline = true,
            compatibility = 89,
            likesYou = true
        ),
        DatingProfile(
            id = "arjun",
            name = "Arjun",
            age = 28,
            city = "Bandra West, Mumbai",
            distanceKm = 15,
            occupation = "Architect & Runner",
            company = "Studio Coast",
            education = "SPA Delhi",
            heightCm = 183,
            lookingFor = "Long-term relationship",
            bio = "Half-marathon runner, brutalist architecture nerd, and firm believer that sea breeze fixes almost everything.",
            interests = listOf("Running", "Design", "Beaches", "Coffee", "Hiking"),
            prompts = listOf(
                PromptAnswer("My happy place...", "A 6 AM run along the promenade followed by fresh bun maska and chai."),
                PromptAnswer("Teach me something about...", "Whatever rabbit hole you're currently obsessed with."),
                PromptAnswer("Most spontaneous thing I did...", "Booked a one-way train to Goa with a sketchbook and zero itinerary.")
            ),
            primaryPhotoRes = R.drawable.profile_arjun,
            photoTaglines = listOf(
                "Post-run seaside reset",
                "Sunset by the promenade",
                "Sketching coastal light"
            ),
            photoAccentHexes = listOf(0xFF556B4E, 0xFFD68C45, 0xFF3D5A80),
            isVerified = true,
            isOnline = false,
            compatibility = 87,
            likesYou = false
        ),
        DatingProfile(
            id = "rohan",
            name = "Rohan",
            age = 27,
            city = "Jubilee Hills, Hyderabad",
            distanceKm = 18,
            occupation = "Startup Founder & Cyclist",
            company = "Pulse Mobility",
            education = "BITS Pilani",
            heightCm = 179,
            lookingFor = "Still figuring it out",
            bio = "Building electric bikes, baking sourdough with mixed success, and always down for a weekend park ride or late-night biryani run.",
            interests = listOf("Cycling", "Baking", "Running", "Travel", "Dogs"),
            prompts = listOf(
                PromptAnswer("Simple pleasures...", "Warm sourdough straight out of the oven and a crisp Sunday morning breeze."),
                PromptAnswer("A random fact I love...", "Octopuses have three hearts — which feels wildly relatable during playoff season."),
                PromptAnswer("Next trip on my list...", "Cycling through Kyoto's backstreets in autumn.")
            ),
            primaryPhotoRes = R.drawable.profile_rohan,
            photoTaglines = listOf(
                "Botanical park morning walk",
                "Out of office mode",
                "Chasing quiet green trails"
            ),
            photoAccentHexes = listOf(0xFF2D6A4F, 0xFF4F5D75, 0xFFB5654D),
            isVerified = false,
            isOnline = true,
            compatibility = 84,
            likesYou = true
        )
    )

    val initialMatches: List<MatchRecord> = listOf(
        MatchRecord(
            profileId = "ananya",
            matchedAt = System.currentTimeMillis() - 1000L * 60 * 60 * 5,
            isSuperLike = true,
            hasUnread = true
        )
    )

    val initialMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "seed_1",
            matchId = "ananya",
            senderIsMe = false,
            text = "Hey Aarav! Loved that you're into specialty coffee too. Pour-over or cortado? ☕",
            timestamp = System.currentTimeMillis() - 1000L * 60 * 60 * 4
        )
    )

    fun simulatedReplyFor(profile: DatingProfile, userMessage: String): String {
        val lower = userMessage.lowercase()
        return when {
            lower.contains("coffee") || lower.contains("chai") || lower.contains("cafe") || lower.contains("cortado") || lower.contains("pour") ->
                "Ooh great taste! There's a sunlit roastery near ${profile.city.substringBefore(",")} I've been dying to try this weekend."
            lower.contains("music") || lower.contains("song") || lower.contains("concert") || lower.contains("vinyl") ->
                "I'm sending you my current repeat track the moment we grab coffee. What's been on your playlist lately?"
            lower.contains("travel") || lower.contains("trip") || lower.contains("beach") || lower.contains("hike") ->
                "Stop, I'm literally planning a mini getaway right now! Favorite trip you took this year?"
            lower.contains("food") || lower.contains("cook") || lower.contains("dinner") || lower.contains("dosa") ->
                "Say no more — good food is the fastest way to win me over. Should we make it a Friday evening plan?"
            lower.contains("hi") || lower.contains("hey") || lower.contains("hello") ->
                "Hey! So nice to hear from you 😊 How's your week looking so far?"
            lower.contains("?") ->
                "Honestly? I love that question. Let's definitely dig into it in person over something warm and delicious."
            else ->
                "Haha I love that energy! Tell me more — what's one thing you're weirdly excited about right now?"
        }
    }

    val icebreakers: List<String> = listOf(
        "What's your go-to Sunday morning ritual?",
        "Best coffee spot in town — go!",
        "Two truths and a lie, your turn",
        "Last song that made you smile?"
    )
}
