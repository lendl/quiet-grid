package com.quietgrid.cli.wordsearch

import com.quietgrid.engine.themeclear.ThemeClearTheme

internal val TEST_ANIMALS = ThemeClearTheme(
    themeId = "animals",
    words = listOf(
        "Dog", "Cat", "Horse", "Pony", "Cow", "Bull", "Calf", "Sheep", "Lamb", "Goat", "Pig", "Piglet", "Donkey", "Mule",
        "Camel", "Llama", "Alpaca", "Yak", "Rabbit", "Hare", "Mouse", "Rat", "Hamster", "Gerbil", "Squirrel", "Chipmunk",
        "Puppy", "Kitten", "Foal", "Cub", "Tiger", "Lion", "Panther", "Jaguar", "Leopard", "Cheetah", "Lynx", "Puma",
        "Cougar", "Wolf", "Fox", "Coyote", "Jackal", "Hyena", "Bear", "Panda", "Koala", "Kangaroo", "Wombat", "Platypus",
        "Raccoon", "Skunk", "Beaver", "Otter", "Weasel", "Ferret", "Mink", "Marten", "Badger", "Hedgehog", "Porcupine",
        "Mole", "Bat", "Sloth", "Armadillo", "Anteater", "Meerkat", "Mongoose", "Deer", "Reindeer",
    ),
)

internal val TEST_FOOD = ThemeClearTheme(
    themeId = "food",
    words = listOf(
        "Apple", "Pear", "Banana", "Mango", "Kiwi", "Grape", "Cherry", "Plum", "Peach", "Nectarine", "Apricot", "Strawberry",
        "Raspberry", "Blackberry", "Blueberry", "Cranberry", "Berry", "Lemon", "Lime", "Orange", "Mandarin", "Tangerine",
        "Grapefruit", "Melon", "Watermelon", "Pineapple", "Papaya", "Guava", "Coconut", "Pomegranate", "Fig", "Date", "Raisin",
        "Olive", "Avocado", "Carrot", "Potato", "Onion", "Garlic", "Pea", "Bean", "Lentil", "Chickpea", "Corn", "Broccoli",
        "Spinach", "Lettuce", "Cabbage", "Kale", "Tomato", "Cucumber", "Pepper", "Chili", "Mushroom", "Celery", "Leek",
        "Pumpkin", "Squash", "Zucchini", "Courgette", "Eggplant", "Aubergine", "Cauliflower", "Asparagus", "Artichoke",
        "Beetroot", "Radish", "Parsnip", "Turnip", "Fennel",
    ),
)

internal val TEST_THEMES = mapOf("en" to listOf(TEST_ANIMALS, TEST_FOOD))
