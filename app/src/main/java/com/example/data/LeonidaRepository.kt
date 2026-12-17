package com.example.data

import com.example.R
import com.example.model.HighwayPath
import com.example.model.LeonidaRegion
import com.example.model.LeonidaRegionId
import com.example.model.MapPoi
import com.example.model.PoiCategory
import com.example.model.RouteInfo
import com.example.ui.theme.BlazeOrange
import com.example.ui.theme.MiamiCyan
import com.example.ui.theme.PalmEmerald
import com.example.ui.theme.PalmViolet
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.ViceCoral
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

object LeonidaRepository {

    val regions: List<LeonidaRegion> = listOf(
        LeonidaRegion(
            id = LeonidaRegionId.VICE_CITY,
            name = "Vice City",
            county = "Vice-Dale County",
            tagline = "Neon skyline, Art Deco boulevards & sunlit barrier beaches",
            description = "The pulsing coastal capital of Leonida. From pastel Ocean Beach hotels and Starfish Island estates to the busy docks of Port Vice City and Downtown high-rises, Vice City packs dense verticality, beachfront boardwalks, and coastal marinas into one sprawling metropolis.",
            centerX = 0.77f,
            centerY = 0.56f,
            recommendedZoom = 2.8f,
            accentColor = ViceCoral,
            bannerRes = R.drawable.img_region_vice_city_1797529906530,
            highlights = listOf("Ocean Beach", "Starfish Island", "Downtown Skyline", "Vice International", "Little Cuba")
        ),
        LeonidaRegion(
            id = LeonidaRegionId.LEONIDA_KEYS,
            name = "Leonida Keys",
            county = "Mariana County",
            tagline = "Tropical coral archipelago linked by the Overseas Causeway",
            description = "A sun-drenched ribbon of tropical islands arching across turquoise shoals south of the mainland. Linked by sweeping ocean bridges, the Keys are home to Key Lento, Catalan Key, Riquezas Keys, bustling dive marinas, and the remote Mile Zero Air Station.",
            centerX = 0.54f,
            centerY = 0.85f,
            recommendedZoom = 2.6f,
            accentColor = MiamiCyan,
            bannerRes = R.drawable.img_region_keys_wetlands_1797529908024,
            highlights = listOf("Overseas Causeway", "Key Lento", "Riquezas Reefs", "Mile Zero Airfield")
        ),
        LeonidaRegion(
            id = LeonidaRegionId.GRASSRIVERS,
            name = "Grassrivers",
            county = "Mariana & Vice-Dale",
            tagline = "Untamed sawgrass wetlands, mangrove deltas & airboat channels",
            description = "An expansive wetland wilderness stretching across southwestern Leonida. Navigating Grassrivers means trading asphalt for airboats, wooden boardwalk lookouts, dense cypress channels, and hidden swamp outposts teeming with coastal wildlife.",
            centerX = 0.52f,
            centerY = 0.65f,
            recommendedZoom = 2.5f,
            accentColor = PalmEmerald,
            bannerRes = R.drawable.img_region_keys_wetlands_1797529908024,
            highlights = listOf("Airboat Channels", "Mangrove Delta", "Sawgrass Sanctuary", "Alligator Causeway")
        ),
        LeonidaRegion(
            id = LeonidaRegionId.PORT_GELLHORN,
            name = "Port Gellhorn",
            county = "Kelly County",
            tagline = "Gulf Coast industrial harbor, classic motel strips & raceways",
            description = "A sun-baked Gulf Coast port hub with deep maritime roots and gritty roadside energy. Expect busy container terminals, vintage palm-lined motels, custom garages, gulfside fishing piers, and roaring weekend motorsport parks.",
            centerX = 0.27f,
            centerY = 0.37f,
            recommendedZoom = 2.6f,
            accentColor = BlazeOrange,
            bannerRes = R.drawable.img_region_west_north_1797529909206,
            highlights = listOf("Gellhorn Harbor", "Motel Row", "Gellhorn Raceway", "Thrillbilly Mud Park")
        ),
        LeonidaRegion(
            id = LeonidaRegionId.AMBROSIA,
            name = "Ambrosia & Lake Leonida",
            county = "Leonard & Central Counties",
            tagline = "Inland freshwater sea, sugar refineries & heartland highways",
            description = "Leonida's vast agricultural and industrial heartland anchored by the sweeping waters of Lake Leonida. Long open highways link the Allied Crystal sugar refinery, lakeside boat ramps, dirt speedways, and rural crossroads.",
            centerX = 0.61f,
            centerY = 0.33f,
            recommendedZoom = 2.4f,
            accentColor = SunsetGold,
            bannerRes = R.drawable.img_region_west_north_1797529909206,
            highlights = listOf("Lake Leonida", "Allied Crystal", "Ambrosia Speedway", "Sugarbelt Highway")
        ),
        LeonidaRegion(
            id = LeonidaRegionId.MOUNT_KALAGA,
            name = "Mount Kalaga",
            county = "Lummox County",
            tagline = "Forested highland ridges, backcountry trails & seaplane coves",
            description = "Rising along Leonida's northern frontier, Mount Kalaga National Park trades coastal flatlands for misty pine ridges, scenic canyon overlooks, rugged off-road fire trails, ranger outposts, and sheltered northern seaplane coves.",
            centerX = 0.39f,
            centerY = 0.13f,
            recommendedZoom = 2.4f,
            accentColor = PalmViolet,
            bannerRes = R.drawable.img_region_west_north_1797529909206,
            highlights = listOf("Kalaga Summit", "Pine Ridge Overlook", "Ranger Station", "Northbay Seaplanes")
        )
    )

    val pois: List<MapPoi> = listOf(
        // --- VICE CITY & VICE-DALE COUNTY (10 POIs) ---
        MapPoi(
            id = "vc_ocean_beach",
            name = "Ocean Beach Strip",
            subtitle = "Art Deco Oceanfront Boulevard",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.LANDMARK,
            x = 0.825f,
            y = 0.565f,
            description = "Iconic neon-lit beachfront strip lined with pastel Art Deco hotels, palm promenades, open-air cafes, and classic sports cars cruising along the Atlantic shoreline.",
            explorerTip = "Visit at dusk for the brightest neon reflections along the boardwalk and quick access to beachside water-craft rentals.",
            highlights = listOf("Art Deco Hotels", "Boardwalk", "Beach Volleyball", "Sunset Cruise")
        ),
        MapPoi(
            id = "vc_washington_beach",
            name = "Washington Beach Pier",
            subtitle = "Coastal Viewpoint & Surf Break",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.VIEWPOINT,
            x = 0.832f,
            y = 0.525f,
            description = "A sweeping timber-and-concrete ocean pier stretching into turquoise surf with panoramic views across the barrier island skyline and incoming yachts.",
            explorerTip = "Great vantage point for spotting ocean wildlife and lining up coastal helicopter approaches.",
            highlights = listOf("360° Ocean View", "Yacht Channel", "Photo Spot")
        ),
        MapPoi(
            id = "vc_downtown",
            name = "Downtown Vice City",
            subtitle = "Financial & High-Rise Core",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.LANDMARK,
            x = 0.768f,
            y = 0.542f,
            description = "Towering glass skyscrapers, elevated transit tracks, bayfront plazas, and rooftop helipads form the dense vertical centerpiece of Vice-Dale County.",
            explorerTip = "Multi-level parking decks here provide easy rooftop access and stunt lines across the bayfront.",
            highlights = listOf("Helipads", "Metrorail", "Bayfront Plaza")
        ),
        MapPoi(
            id = "vc_starfish_island",
            name = "Starfish Island",
            subtitle = "Luxury Causeway Enclave",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.PROPERTY,
            x = 0.798f,
            y = 0.550f,
            description = "An exclusive gated island bridging Downtown and Vice Beach, dotted with waterfront mansions, private deep-water boat slips, and manicured palm drives.",
            explorerTip = "Both east and west bridge approaches feature clear sightlines—ideal for high-speed crossings.",
            highlights = listOf("Waterfront Estates", "Private Docks", "Causeway Link")
        ),
        MapPoi(
            id = "vc_little_cuba",
            name = "Little Cuba Plaza",
            subtitle = "Cultural Hub & Cafes",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.SERVICE,
            x = 0.728f,
            y = 0.568f,
            description = "A lively neighborhood celebrated for colorful street murals, ventanita espresso counters, domino parks, custom auto garages, and vintage boutiques.",
            explorerTip = "Check the neighborhood custom shop on the avenue for classic lowrider upgrades and paint jobs.",
            highlights = listOf("Street Murals", "Custom Garage", "Domino Park")
        ),
        MapPoi(
            id = "vc_decor_district",
            name = "Decor District",
            subtitle = "Design Galleries & Rooftop Lounges",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.COLLECTIBLE,
            x = 0.790f,
            y = 0.482f,
            description = "Trendy midtown neighborhood blending modernist showrooms, vibrant alley art installations, and hidden rooftop collectible caches.",
            explorerTip = "Look behind the spiral outdoor staircase near the main gallery courtyard for a hidden Leonida postcard.",
            highlights = listOf("Gallery Row", "Postcard #04", "Rooftop Access")
        ),
        MapPoi(
            id = "vc_leaf_links",
            name = "Leaf Links Country Club",
            subtitle = "Island Fairways & Clubhouses",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.ACTIVITY,
            x = 0.818f,
            y = 0.445f,
            description = "Emerald waterfront golf courses woven across sheltered bay islands with tennis courts, caddy carts, and manicured coastal lagoons.",
            explorerTip = "Grab a utility cart along the north fairway to explore the island bridges without highway traffic.",
            highlights = listOf("9-Hole Golf", "Tennis Courts", "Waterfront Club")
        ),
        MapPoi(
            id = "vc_port_vice",
            name = "Port Vice City",
            subtitle = "Cruise & Cargo Terminals",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.STUNT_JUMP,
            x = 0.806f,
            y = 0.608f,
            description = "Massive deep-water port bustling with neon-lit cruise liners, towering gantry cranes, stacked shipping containers, and dockside barge ramps.",
            explorerTip = "Line up along Pier 4 with a high-acceleration sports bike to clear the container-barge Stunt Jump.",
            highlights = listOf("Cruise Terminal", "Container Stunt Jump", "Cargo Docks")
        ),
        MapPoi(
            id = "vc_airport",
            name = "Vice International Airport",
            subtitle = "Major Aviation Hub & Hangars",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.SERVICE,
            x = 0.718f,
            y = 0.635f,
            description = "Leonida's largest international airport featuring dual parallel runways, sweeping curved terminal roofs, private charter aprons, and rental hangars.",
            explorerTip = "The south charter apron offers quick access to light twin-engine planes and sight-seeing choppers.",
            highlights = listOf("Dual Runways", "Charter Hangars", "Flight School")
        ),
        MapPoi(
            id = "vc_hamlet",
            name = "Hamlet Safehouse",
            subtitle = "Suburban South Vice-Dale",
            region = LeonidaRegionId.VICE_CITY,
            county = "Vice-Dale County",
            category = PoiCategory.PROPERTY,
            x = 0.708f,
            y = 0.684f,
            description = "A quiet palm-shaded suburban bungalow sitting right along the southern gateway between Vice City and the Overseas Keys Highway.",
            explorerTip = "Features a two-car garage and quick highway on-ramp for rapid trips down into the Keys.",
            highlights = listOf("2-Car Garage", "Keys Gateway", "Fast Save Point")
        ),

        // --- LEONIDA KEYS (6 POIs) ---
        MapPoi(
            id = "keys_key_lento",
            name = "Key Lento",
            subtitle = "Upper Archipelago Gateway",
            region = LeonidaRegionId.LEONIDA_KEYS,
            county = "Mariana County",
            category = PoiCategory.LANDMARK,
            x = 0.728f,
            y = 0.758f,
            description = "The first major island along the Overseas Causeway, famous for coral reef snorkel charters, breezy tiki piers, and laid-back marina storefronts.",
            explorerTip = "Rent a jet ski at the north slip to explore the shallow sandbars surrounding the causeway pilings.",
            highlights = listOf("Coral Reef Park", "Tiki Pier", "Boat Launch")
        ),
        MapPoi(
            id = "keys_catalan",
            name = "Catalan Key Bridge Jump",
            subtitle = "Broken Old Causeway Span",
            region = LeonidaRegionId.LEONIDA_KEYS,
            county = "Mariana County",
            category = PoiCategory.STUNT_JUMP,
            x = 0.636f,
            y = 0.830f,
            description = "Adjacent to the modern highway sits a weathered historic bridge section with a dramatic broken gap suspended above vivid turquoise water.",
            explorerTip = "Approach from the northeast ramp at top speed to stick the landing on the lower fishing pier.",
            highlights = listOf("Historic Bridge", "Ocean Gap Jump", "Fishing Pier")
        ),
        MapPoi(
            id = "keys_riquezas",
            name = "Riquezas Keys",
            subtitle = "Mid-Archipelago Resort Isles",
            region = LeonidaRegionId.LEONIDA_KEYS,
            county = "Mariana County",
            category = PoiCategory.PROPERTY,
            x = 0.532f,
            y = 0.870f,
            description = "A picturesque cluster of sunlit islands offering stilted waterfront cabanas, seaplane docks, and serene views of both sunrise and sunset over open water.",
            explorerTip = "Ideal coastal staging base with a private boat slip right outside the front porch.",
            highlights = listOf("Stilt Cabana", "Private Slip", "Seaplane Mooring")
        ),
        MapPoi(
            id = "keys_gator_marina",
            name = "Gator Keys Marina",
            subtitle = "Deep-Sea Charter & Boatyard",
            region = LeonidaRegionId.LEONIDA_KEYS,
            county = "Mariana County",
            category = PoiCategory.SERVICE,
            x = 0.428f,
            y = 0.884f,
            description = "Full-service marine hub offering speedboat tuning, diving gear lockers, fuel docks, and deep-sea fishing excursions.",
            explorerTip = "Equip scuba gear here before exploring the sunken wrecks west of Mile Zero.",
            highlights = listOf("Boat Mod Shop", "Scuba Locker", "Charter Fleet")
        ),
        MapPoi(
            id = "keys_mile_zero",
            name = "Mile Zero Air Station",
            subtitle = "Southernmost Outpost & Runway",
            region = LeonidaRegionId.LEONIDA_KEYS,
            county = "Mariana County",
            category = PoiCategory.LANDMARK,
            x = 0.356f,
            y = 0.900f,
            description = "The dramatic southern terminus of Leonida's island highway, featuring a windswept coastal runway, historic lighthouse, and colorful harbor promenade.",
            explorerTip = "Climb the historic lighthouse spiral stairs for an uninterrupted panorama of the entire reef chain.",
            highlights = listOf("Southernmost Point", "Lighthouse", "Island Airstrip")
        ),
        MapPoi(
            id = "keys_reef_relic",
            name = "Emerald Atoll Shipwreck",
            subtitle = "Underwater Collectible Site",
            region = LeonidaRegionId.LEONIDA_KEYS,
            county = "Mariana County",
            category = PoiCategory.COLLECTIBLE,
            x = 0.236f,
            y = 0.910f,
            description = "A shallow coral-encrusted schooner resting on bright white sand off the far western atolls, surrounded by vibrant tropical reef schools.",
            explorerTip = "Swim through the split midship hull to collect the Brass Sextant Reef Relic.",
            highlights = listOf("Reef Relic #01", "Coral Atoll", "Dive Spot")
        ),

        // --- GRASSRIVERS (6 POIs) ---
        MapPoi(
            id = "gr_airboat_outpost",
            name = "Grassrivers Airboat Outpost",
            subtitle = "Wetland Tours & Launches",
            region = LeonidaRegionId.GRASSRIVERS,
            county = "Vice-Dale County",
            category = PoiCategory.ACTIVITY,
            x = 0.562f,
            y = 0.630f,
            description = "Rustic wooden dock complex serving as the main launching point for high-speed airboat runs across the winding sawgrass channels.",
            explorerTip = "Airboats skim effortlessly across shallow mudbanks where standard boats run aground.",
            highlights = listOf("Airboat Races", "Guided Tours", "Boardwalk Dock")
        ),
        MapPoi(
            id = "gr_mangrove_tower",
            name = "Mangrove Watchtower",
            subtitle = "Elevated Wetland Overlook",
            region = LeonidaRegionId.GRASSRIVERS,
            county = "Mariana County",
            category = PoiCategory.VIEWPOINT,
            x = 0.492f,
            y = 0.682f,
            description = "A weathered timber observation tower rising high above twisted mangrove canopies, overlooking miles of shimmering river deltas.",
            explorerTip = "Bring binoculars or a camera lens—rare wetland birds nest on the western sandbars at sunrise.",
            highlights = listOf("Timber Tower", "Wildlife Spotting", "Delta Panorama")
        ),
        MapPoi(
            id = "gr_cypress_docks",
            name = "Cypress Bayou Hideaway",
            subtitle = "Remote Stilt Cabin",
            region = LeonidaRegionId.GRASSRIVERS,
            county = "Mariana County",
            category = PoiCategory.PROPERTY,
            x = 0.528f,
            y = 0.728f,
            description = "Secluded cypress-wood cabin perched deep inside the southern bayous, accessible via narrow water channels or lifted off-road trucks.",
            explorerTip = "Stocked with a moored airboat right beneath the deck for rapid escapes into the delta.",
            highlights = listOf("Bayou Cabin", "Airboat Mooring", "Off-Grid Base")
        ),
        MapPoi(
            id = "gr_sawgrass_sanctuary",
            name = "Sawgrass Sanctuary",
            subtitle = "Protected Marsh Reserve",
            region = LeonidaRegionId.GRASSRIVERS,
            county = "Kelly County",
            category = PoiCategory.COLLECTIBLE,
            x = 0.436f,
            y = 0.568f,
            description = "Peaceful elevated boardwalk winding through golden sawgrass meadows and clear freshwater sloughs rich in native flora.",
            explorerTip = "Inspect the abandoned ranger boat shed at the end of the north loop for a rare wildlife badge.",
            highlights = listOf("Nature Boardwalk", "Collectible #08", "Freshwater Springs")
        ),
        MapPoi(
            id = "gr_alligator_causeway",
            name = "Everglade Causeway",
            subtitle = "East-West Trans-Swamp Highway",
            region = LeonidaRegionId.GRASSRIVERS,
            county = "Vice-Dale County",
            category = PoiCategory.STUNT_JUMP,
            x = 0.612f,
            y = 0.550f,
            description = "Arrow-straight elevated highway slicing across the wetlands between Vice City and the Gulf Coast, flanked by drainage canals and maintenance ramps.",
            explorerTip = "Use the angled culvert embankment near milepost 14 to vault cleanly over the south canal.",
            highlights = listOf("High-Speed Straight", "Canal Stunt Jump", "Rest Turnout")
        ),
        MapPoi(
            id = "gr_delta_camp",
            name = "Ten-Thousand Channels",
            subtitle = "Labyrinth Coastal Estuary",
            region = LeonidaRegionId.GRASSRIVERS,
            county = "Mariana County",
            category = PoiCategory.VIEWPOINT,
            x = 0.440f,
            y = 0.645f,
            description = "An intricate mosaic of mangrove islands where freshwater rivers meet the warm Gulf tides, creating shimmering sunset channels.",
            explorerTip = "Mark your route carefully—the narrow mangrove tunnels twist back on themselves.",
            highlights = listOf("Kayak Trails", "Tidal Estuary", "Sunset Channel")
        ),

        // --- PORT GELLHORN & KELLY COUNTY (6 POIs) ---
        MapPoi(
            id = "pg_harbor",
            name = "Port Gellhorn Harbor",
            subtitle = "Gulf Industrial & Maritime Hub",
            region = LeonidaRegionId.PORT_GELLHORN,
            county = "Kelly County",
            category = PoiCategory.LANDMARK,
            x = 0.252f,
            y = 0.358f,
            description = "The working-class beating heart of western Leonida—bustling shipyards, shrimp trawlers, drawbridges, and neon-signed bayfront diners.",
            explorerTip = "Watch the drawbridge schedule during rush hour or take the elevated bypass ramp to save time.",
            highlights = listOf("Drawbridge", "Shipyards", "Seafood Docks")
        ),
        MapPoi(
            id = "pg_motel_row",
            name = "Gellhorn Palms Motel",
            subtitle = "Classic Roadside Safehouse",
            region = LeonidaRegionId.PORT_GELLHORN,
            county = "Kelly County",
            category = PoiCategory.PROPERTY,
            x = 0.304f,
            y = 0.336f,
            description = "Sun-faded turquoise roadside motel featuring a vintage neon sign, courtyard pool, and direct access to the main Kelly County highway.",
            explorerTip = "Convenient central launchpad for exploring both Port Gellhorn and inland Ambrosia.",
            highlights = listOf("Vintage Neon", "Courtyard Parking", "Highway Access")
        ),
        MapPoi(
            id = "pg_raceway",
            name = "Port Gellhorn Raceway",
            subtitle = "Asphalt Circuit & Drift Track",
            region = LeonidaRegionId.PORT_GELLHORN,
            county = "Kelly County",
            category = PoiCategory.ACTIVITY,
            x = 0.326f,
            y = 0.428f,
            description = "Open-air motorsport complex featuring a sweeping oval, technical infield drift corners, and weekend time-trial leaderboards.",
            explorerTip = "Switch to street-spec tires at the paddock garage for tighter cornering through Turn 3.",
            highlights = listOf("Time Trials", "Drift Arena", "Paddock Garage")
        ),
        MapPoi(
            id = "pg_kelly_strip",
            name = "Kelly County Plaza",
            subtitle = "Mod Shops & Roadside Services",
            region = LeonidaRegionId.PORT_GELLHORN,
            county = "Kelly County",
            category = PoiCategory.SERVICE,
            x = 0.205f,
            y = 0.280f,
            description = "Sprawling coastal strip mall lined with performance auto workshops, retro apparel stores, barbershops, and late-night taco stands.",
            explorerTip = "One-stop pit stop for full vehicle resprays, turbo tuning, and fresh coastal outfits.",
            highlights = listOf("Auto Customs", "Apparel", "Barbershop")
        ),
        MapPoi(
            id = "pg_gulfside_pier",
            name = "Gulfside Marina & Pier",
            subtitle = "Western Sunset Promenade",
            region = LeonidaRegionId.PORT_GELLHORN,
            county = "Kelly County",
            category = PoiCategory.VIEWPOINT,
            x = 0.214f,
            y = 0.388f,
            description = "Wide sandy Gulf beach and lantern-lit wooden boardwalk famous for calm emerald waves and vibrant golden-purple sunsets.",
            explorerTip = "Rent a catamaran from the south boathouse for smooth cruising along the Kelly barrier isles.",
            highlights = listOf("Gulf Sunset", "Catamaran Rental", "Boardwalk Arcade")
        ),
        MapPoi(
            id = "pg_mud_park",
            name = "Thrillbilly Mud Park",
            subtitle = "Off-Road Monster & Dirt Arena",
            region = LeonidaRegionId.PORT_GELLHORN,
            county = "Kelly County",
            category = PoiCategory.ACTIVITY,
            x = 0.362f,
            y = 0.476f,
            description = "Boisterous rural dirt park dedicated to lifted 4x4 trucks, mud-bogging pits, freestyle motocross jumps, and tailgating festivals.",
            explorerTip = "Bring a high-clearance trophy truck or ATV—low-slung sports cars bog down fast in the main pit.",
            highlights = listOf("Mud Bogging", "Dirt Jumps", "4x4 Meetups")
        ),

        // --- AMBROSIA & LAKE LEONIDA (5 POIs) ---
        MapPoi(
            id = "amb_lake_marina",
            name = "Lake Leonida Marina",
            subtitle = "Inland Sea Boat Ramp & Dike",
            region = LeonidaRegionId.AMBROSIA,
            county = "Leonard County",
            category = PoiCategory.LANDMARK,
            x = 0.620f,
            y = 0.272f,
            description = "Scenic shoreline promenade and elevated scenic dike overlooking Leonida's colossal freshwater inland lake, dotted with bass boats and lakeside piers.",
            explorerTip = "The perimeter dike trail is an uninterrupted cycling and dirt-bike loop around the entire lake.",
            highlights = listOf("Scenic Dike", "Bass Fishing", "Lakeside Docks")
        ),
        MapPoi(
            id = "amb_allied_crystal",
            name = "Allied Crystal Refinery",
            subtitle = "Industrial Heartland Landmark",
            region = LeonidaRegionId.AMBROSIA,
            county = "Leonard County",
            category = PoiCategory.LANDMARK,
            x = 0.688f,
            y = 0.352f,
            description = "Towering industrial sugar-refining plant surrounded by emerald cane fields, freight rail spurs, and towering metallic silos visible for miles.",
            explorerTip = "Railroad crossings run frequently here—time your crossings or use the south overpass.",
            highlights = listOf("Freight Rail", "Industrial Silos", "Cane Fields")
        ),
        MapPoi(
            id = "amb_speedway",
            name = "Ambrosia Dirt Speedway",
            subtitle = "Heartland Stock Car Oval",
            region = LeonidaRegionId.AMBROSIA,
            county = "Central County",
            category = PoiCategory.ACTIVITY,
            x = 0.542f,
            y = 0.354f,
            description = "Floodlit clay oval track where muscle cars and rally hatchbacks battle door-to-door under stadium towers every evening.",
            explorerTip = "Feather the throttle through the banked clay turns to maintain drift momentum.",
            highlights = listOf("Clay Oval", "Night Races", "Grandstands")
        ),
        MapPoi(
            id = "amb_sugarbelt_cache",
            name = "Old Windmill Grain Silo",
            subtitle = "Farmland Hidden Collectible",
            region = LeonidaRegionId.AMBROSIA,
            county = "Leonard County",
            category = PoiCategory.COLLECTIBLE,
            x = 0.642f,
            y = 0.415f,
            description = "A sunlit rustic farmstead along the Sugarbelt corridor with a creaking steel windmill and vintage wooden barn.",
            explorerTip = "Climb the side ladder onto the loft rafters to uncover a classic Leonida license plate collectible.",
            highlights = listOf("Vintage Plate #03", "Barn Loft", "Rural Shortcut")
        ),
        MapPoi(
            id = "amb_leonard_crossing",
            name = "Leonard County Truck Stop",
            subtitle = "Interstate Fuel & Mod Bay",
            region = LeonidaRegionId.AMBROSIA,
            county = "Leonard County",
            category = PoiCategory.SERVICE,
            x = 0.764f,
            y = 0.320f,
            description = "Sprawling 24-hour highway plaza connecting northern coastal expressways to Lake Leonida, complete with a neon diner and heavy-duty repair bay.",
            explorerTip = "Fastest repair stop when cruising down from Mount Kalaga toward Vice City.",
            highlights = listOf("24/7 Diner", "Repair Bay", "Expressway Ramp")
        ),

        // --- MOUNT KALAGA & LUMMOX COUNTY (5 POIs) ---
        MapPoi(
            id = "mk_summit",
            name = "Mount Kalaga Summit",
            subtitle = "Highest Peak in Leonida",
            region = LeonidaRegionId.MOUNT_KALAGA,
            county = "Lummox County",
            category = PoiCategory.VIEWPOINT,
            x = 0.452f,
            y = 0.112f,
            description = "Misty granite ridge rising above ancient pine forests, offering sweeping views across northern lakes, canyon rivers, and distant coastlines.",
            explorerTip = "Grab a parachute from the summit shelter before leaping down toward the lake basin.",
            highlights = listOf("Summit Overlook", "Parachute Launch", "Fire Lookout")
        ),
        MapPoi(
            id = "mk_ranger_station",
            name = "Kalaga Ranger Station",
            subtitle = "National Park Basecamp",
            region = LeonidaRegionId.MOUNT_KALAGA,
            county = "Lummox County",
            category = PoiCategory.SERVICE,
            x = 0.342f,
            y = 0.145f,
            description = "Timber park headquarters serving hikers, off-roaders, and kayakers with trail maps, bike racks, and supply cabins.",
            explorerTip = "Mountain bikes parked by the trailhead sign make descending the switchbacks a blast.",
            highlights = listOf("Trailhead", "Bike Rentals", "Campground")
        ),
        MapPoi(
            id = "mk_pine_overlook",
            name = "Pine Ridge Cabin",
            subtitle = "Highland Wilderness Retreat",
            region = LeonidaRegionId.MOUNT_KALAGA,
            county = "Lummox County",
            category = PoiCategory.PROPERTY,
            x = 0.576f,
            y = 0.102f,
            description = "Cozy cedar A-frame retreat tucked among tall pines with a stone firepit, gravel driveway, and panoramic valley views.",
            explorerTip = "Includes a dedicated off-road parking pad and immediate access to the northeast forest trails.",
            highlights = listOf("A-Frame Cabin", "Off-Road Pad", "Quiet Hideaway")
        ),
        MapPoi(
            id = "mk_northbay_seaplane",
            name = "Northbay Seaplane Base",
            subtitle = "Northwest Cove Aviation Dock",
            region = LeonidaRegionId.MOUNT_KALAGA,
            county = "Lummox County",
            category = PoiCategory.SERVICE,
            x = 0.140f,
            y = 0.088f,
            description = "Sheltered turquoise northern bay featuring wooden floatplane piers, a corrugated steel hangar, and calm water takeoff lanes.",
            explorerTip = "Take off in an amphibious seaplane here to hop directly to Lake Leonida or the Keys.",
            highlights = listOf("Floatplane Dock", "Fuel Pier", "Scenic Flights")
        ),
        MapPoi(
            id = "mk_canyon_jump",
            name = "Lummox Gorge Ramp",
            subtitle = "Highland Timber Stunt Jump",
            region = LeonidaRegionId.MOUNT_KALAGA,
            county = "Lummox County",
            category = PoiCategory.STUNT_JUMP,
            x = 0.484f,
            y = 0.184f,
            description = "A steep logging ramp overlooking a rushing pine-lined river gorge on the southern descent of Mount Kalaga.",
            explorerTip = "A lightweight motocross bike or rally coupe clears the gorge cleanly onto the far ridge road.",
            highlights = listOf("Gorge Stunt Jump", "Logging Trail", "River Crossing")
        )
    )

    val highways: List<HighwayPath> = listOf(
        // East Coast Vice Expressway (I-97)
        HighwayPath(
            name = "Vice Expressway (I-97)",
            points = listOf(
                0.70f to 0.02f,
                0.76f to 0.16f,
                0.79f to 0.32f,
                0.80f to 0.46f,
                0.77f to 0.56f,
                0.74f to 0.65f,
                0.72f to 0.72f
            )
        ),
        // Overseas Keys Causeway (Bridge)
        HighwayPath(
            name = "Overseas Keys Causeway",
            isBridge = true,
            points = listOf(
                0.72f to 0.72f,
                0.73f to 0.76f,
                0.69f to 0.80f,
                0.63f to 0.83f,
                0.56f to 0.86f,
                0.48f to 0.88f,
                0.41f to 0.89f,
                0.35f to 0.90f
            )
        ),
        // Cross-State Everglade Corridor
        HighwayPath(
            name = "Everglade Parkway",
            points = listOf(
                0.77f to 0.54f,
                0.66f to 0.54f,
                0.55f to 0.55f,
                0.44f to 0.52f,
                0.34f to 0.45f,
                0.28f to 0.36f
            )
        ),
        // Gulf Coast Highway
        HighwayPath(
            name = "Kelly Gulf Highway",
            points = listOf(
                0.12f to 0.04f,
                0.15f to 0.15f,
                0.20f to 0.27f,
                0.27f to 0.35f,
                0.33f to 0.44f
            )
        ),
        // Heartland Ambrosia Route
        HighwayPath(
            name = "Ambrosia Heartland Route",
            points = listOf(
                0.27f to 0.35f,
                0.42f to 0.34f,
                0.55f to 0.35f,
                0.66f to 0.36f,
                0.79f to 0.33f
            )
        ),
        // Northern Mount Kalaga Loop
        HighwayPath(
            name = "Kalaga Highland Parkway",
            points = listOf(
                0.16f to 0.11f,
                0.32f to 0.14f,
                0.46f to 0.12f,
                0.59f to 0.11f,
                0.73f to 0.16f
            )
        )
    )

    fun regionById(id: LeonidaRegionId): LeonidaRegion =
        regions.first { it.id == id }

    fun nearestRegion(x: Float, y: Float): LeonidaRegion {
        return regions.minByOrNull { hypot((it.centerX - x).toDouble(), (it.centerY - y).toDouble()) }
            ?: regions.first()
    }

    fun formatGridSector(x: Float, y: Float): String {
        val cols = listOf("A", "B", "C", "D", "E", "F")
        val colIdx = (x * cols.size).toInt().coerceIn(0, cols.lastIndex)
        val rowIdx = (y * 8).toInt().coerceIn(0, 7) + 1
        return "${cols[colIdx]}$rowIdx"
    }

    fun formatGpsCoordinates(x: Float, y: Float): String {
        // Maps normalized 0..1 coordinates to realistic southern Florida / Leonida lat-lon
        val lat = 27.65 - (y * 3.10)
        val lon = 82.45 - (x * 2.45)
        return String.format("%.3f°N, %.3f°W", lat, lon)
    }

    fun calculateRoute(
        originId: String,
        originName: String,
        originX: Float,
        originY: Float,
        destId: String,
        destName: String,
        destX: Float,
        destY: Float
    ): RouteInfo {
        val normDist = hypot((destX - originX).toDouble(), (destY - originY).toDouble())
        // Approximate 1.0 map height ≈ 14.5 in-game miles across Leonida
        val miles = max(0.2, normDist * 14.5)
        val km = miles * 1.60934
        val driveMin = max(1, (miles / 1.05).roundToInt())
        val chopperMin = max(1, (miles / 2.6).roundToInt())
        return RouteInfo(
            originId = originId,
            originName = originName,
            originX = originX,
            originY = originY,
            destinationId = destId,
            destinationName = destName,
            destinationX = destX,
            destinationY = destY,
            distanceMiles = miles,
            distanceKm = km,
            driveMinutes = driveMin,
            chopperMinutes = chopperMin
        )
    }
}
