export interface Puzzle {
  id: string;
  subject: "math" | "vocabulary" | "gk";
  level: "beginner" | "intermediate" | "medium" | "heavy";
  difficulty: number;
  question: string;
  answer: string;
  options?: string[];
  inputType: "number" | "choice" | "text";
  hints: string[];
  timeLimit: number;
}

function puzzle(
  id: string,
  subject: Puzzle["subject"],
  level: Puzzle["level"],
  difficulty: number,
  question: string,
  answer: string,
  inputType: Puzzle["inputType"],
  hints: string[],
  timeLimit: number,
  options?: string[]
): Puzzle {
  return {
    id,
    subject,
    level,
    difficulty,
    question,
    answer,
    inputType,
    hints,
    timeLimit,
    ...(options ? { options } : {}),
  };
}

const BEGINNER_MATH: Puzzle[] = [
  puzzle("B-M-001", "math", "beginner", 1, "What is 5 + 3?", "8", "number", ["Count 5 fingers, then count 3 more", "It is less than 10", "It is an even number"], 60),
  puzzle("B-M-002", "math", "beginner", 1, "What is 20 - 7?", "13", "number", ["Count backwards from 20", "It is a teen number", "It is an odd number"], 60),
  puzzle("B-M-003", "math", "beginner", 1, "What is 4 x 5?", "20", "number", ["Count by 5s four times", "It equals two tens", "Think of 4 nickels in cents"], 60),
  puzzle("B-M-004", "math", "beginner", 2, "What is 9 + 6?", "15", "number", ["9 + 1 = 10, then add 5 more", "It is an odd number", "It ends in 5"], 60),
  puzzle("B-M-005", "math", "beginner", 2, "What is 12 - 5?", "7", "number", ["Start at 12, count back 5", "It is a single digit", "It is an odd number"], 60),
  puzzle("B-M-006", "math", "beginner", 1, "What is 3 x 4?", "12", "number", ["Add 3 four times", "It is a dozen", "Think of months in a year"], 60),
  puzzle("B-M-007", "math", "beginner", 2, "What is 5 + 9?", "14", "number", ["9 + 1 = 10, then add 4 more", "It is a teen number", "It is an even number"], 60),
  puzzle("B-M-008", "math", "beginner", 2, "What is 16 - 8?", "8", "number", ["8 + 8 = 16", "It is half of 16", "It is a single digit"], 60),
  puzzle("B-M-009", "math", "beginner", 2, "What is 6 x 2?", "12", "number", ["Double 6", "It is the same as a dozen", "It is an even number"], 60),
  puzzle("B-M-010", "math", "beginner", 2, "What is 11 + 9?", "20", "number", ["11 + 9 is the same as 10 + 10", "It is a round number", "Two tens"], 60),
  puzzle("B-M-011", "math", "beginner", 1, "What is 15 - 6?", "9", "number", ["Count back 6 from 15", "It is a single digit", "It is the largest single digit"], 60),
  puzzle("B-M-012", "math", "beginner", 1, "What is 7 x 1?", "7", "number", ["Any number times 1 equals itself", "It is a single digit", "It is an odd number"], 60),
  puzzle("B-M-013", "math", "beginner", 2, "What is 8 + 7?", "15", "number", ["8 + 2 = 10, then add 5 more", "It ends in 5", "It is an odd number"], 60),
  puzzle("B-M-014", "math", "beginner", 1, "What is 14 - 9?", "5", "number", ["Count back 9 from 14", "It is a single digit", "It is an odd number"], 60),
  puzzle("B-M-015", "math", "beginner", 2, "What is 5 x 5?", "25", "number", ["5 counted five times", "A quarter of 100", "It ends in 5"], 60),
  puzzle("B-M-016", "math", "beginner", 2, "What is 6 + 7?", "13", "number", ["6 + 6 = 12, plus 1 more", "It is a teen number", "It is an odd number"], 60),
  puzzle("B-M-017", "math", "beginner", 1, "What is 18 - 9?", "9", "number", ["Half of 18", "It is a single digit", "It is the largest single digit"], 60),
  puzzle("B-M-018", "math", "beginner", 2, "What is 10 + 8?", "18", "number", ["Add 8 to ten", "It is even", "It is a teen number"], 60),
  puzzle("B-M-019", "math", "beginner", 2, "What is 2 x 9?", "18", "number", ["Double 9", "It is even", "It is less than 20"], 60),
  puzzle("B-M-020", "math", "beginner", 2, "What is 30 - 12?", "18", "number", ["30 - 10 = 20, then subtract 2", "It is even", "It is a teen number"], 60),
];

const BEGINNER_VOCAB: Puzzle[] = [
  puzzle("B-V-001", "vocabulary", "beginner", 1, "What is a synonym for \"big\"?", "Large", "choice", ["It means the same as big", "It starts with L", "Think of something huge"], 45, ["Small", "Large", "Tiny", "Short"]),
  puzzle("B-V-002", "vocabulary", "beginner", 1, "What is the opposite of \"hot\"?", "Cold", "choice", ["Think of ice", "It starts with C", "Winter weather is this"], 45, ["Warm", "Cold", "Dry", "Fast"]),
  puzzle("B-V-003", "vocabulary", "beginner", 1, "What is a synonym for \"happy\"?", "Joyful", "choice", ["It means feeling glad", "It starts with J", "Joy + ful"], 45, ["Sad", "Joyful", "Angry", "Bored"]),
  puzzle("B-V-004", "vocabulary", "beginner", 1, "What is the opposite of \"dark\"?", "Light", "choice", ["Turn on a lamp to make it this", "It starts with L", "The sun brings this"], 45, ["Heavy", "Light", "Tall", "Wide"]),
  puzzle("B-V-005", "vocabulary", "beginner", 2, "What is a synonym for \"fast\"?", "Quick", "choice", ["A rabbit is this", "It starts with Q", "Think of a cheetah"], 45, ["Slow", "Quick", "Heavy", "Calm"]),
  puzzle("B-V-006", "vocabulary", "beginner", 2, "What is the opposite of \"old\"?", "Young", "choice", ["A baby is this", "It starts with Y", "Not ancient"], 45, ["Young", "Big", "Tall", "Rich"]),
  puzzle("B-V-007", "vocabulary", "beginner", 2, "What is a synonym for \"small\"?", "Tiny", "choice", ["An ant is this", "It starts with T", "Very very small"], 45, ["Huge", "Tiny", "Wide", "Loud"]),
  puzzle("B-V-008", "vocabulary", "beginner", 2, "What is the opposite of \"loud\"?", "Quiet", "choice", ["In a library you must be this", "It starts with Q", "Shh"], 45, ["Noisy", "Quiet", "Bright", "Fast"]),
  puzzle("B-V-009", "vocabulary", "beginner", 2, "What is a synonym for \"brave\"?", "Courageous", "choice", ["A firefighter is this", "It starts with C", "Not afraid"], 45, ["Timid", "Courageous", "Lazy", "Quiet"]),
  puzzle("B-V-010", "vocabulary", "beginner", 2, "What is the opposite of \"full\"?", "Empty", "choice", ["A glass with nothing in it is this", "It starts with E", "Not full"], 45, ["Heavy", "Empty", "Round", "Flat"]),
  puzzle("B-V-011", "vocabulary", "beginner", 2, "What is a synonym for \"pretty\"?", "Beautiful", "choice", ["A flower can be this", "It starts with B", "Nice to look at"], 45, ["Ugly", "Beautiful", "Scary", "Tall"]),
  puzzle("B-V-012", "vocabulary", "beginner", 2, "What is the opposite of \"wet\"?", "Dry", "choice", ["After using a towel you are this", "It starts with D", "A desert is very this"], 45, ["Dry", "Cold", "Hot", "Hard"]),
];

const BEGINNER_GK: Puzzle[] = [
  puzzle("B-G-001", "gk", "beginner", 1, "How many legs does a spider have?", "8", "number", ["More than 6 but less than 10", "It is an even number", "An octopus also has this many arms"], 45),
  puzzle("B-G-002", "gk", "beginner", 1, "What color do you get when you mix red and blue?", "Purple", "choice", ["It is a royal color", "It starts with P", "Grapes are often this color"], 45, ["Green", "Purple", "Orange", "Brown"]),
  puzzle("B-G-003", "gk", "beginner", 1, "How many days are in a week?", "7", "number", ["Start with Sunday, end with Saturday", "It is an odd number", "Less than 10"], 45),
  puzzle("B-G-004", "gk", "beginner", 1, "What do bees make?", "Honey", "choice", ["It is sweet and sticky", "It starts with H", "Bears love to eat it"], 45, ["Milk", "Honey", "Sugar", "Butter"]),
  puzzle("B-G-005", "gk", "beginner", 1, "How many months are in a year?", "12", "number", ["January is the first, December is the last", "It is a dozen", "Same as the number on a clock"], 45),
  puzzle("B-G-006", "gk", "beginner", 2, "Which animal is known as man's best friend?", "Dog", "choice", ["It barks", "It starts with D", "It wags its tail"], 45, ["Cat", "Dog", "Horse", "Bird"]),
  puzzle("B-G-007", "gk", "beginner", 2, "What shape has 3 sides?", "Triangle", "choice", ["Tri means three", "It starts with T", "Think of a pyramid from the side"], 45, ["Square", "Triangle", "Circle", "Rectangle"]),
  puzzle("B-G-008", "gk", "beginner", 2, "What is the largest animal on Earth?", "Blue Whale", "choice", ["It lives in the ocean", "It is a type of whale", "Its color is in its name"], 45, ["Elephant", "Blue Whale", "Giraffe", "Shark"]),
  puzzle("B-G-009", "gk", "beginner", 2, "How many vowels are in the English alphabet?", "5", "number", ["A, E, I, O, and one more", "The last one is U", "It is an odd number"], 45),
  puzzle("B-G-010", "gk", "beginner", 2, "What season comes after winter?", "Spring", "choice", ["Flowers start to bloom", "It starts with S", "March, April, May"], 45, ["Summer", "Spring", "Autumn", "Winter"]),
  puzzle("B-G-011", "gk", "beginner", 2, "What is the color of a banana?", "Yellow", "choice", ["It is a warm color", "Taxis are often this color", "Sunflowers are this color"], 45, ["Red", "Yellow", "Blue", "Green"]),
  puzzle("B-G-012", "gk", "beginner", 2, "How many fingers does a human have?", "10", "number", ["Count both hands", "5 on each hand", "Two fives"], 45),
  puzzle("B-G-013", "gk", "beginner", 2, "What do caterpillars turn into?", "Butterfly", "choice", ["It has colorful wings", "It starts with B", "Metamorphosis"], 45, ["Bird", "Butterfly", "Beetle", "Bee"]),
  puzzle("B-G-014", "gk", "beginner", 2, "Which animal says \"moo\"?", "Cow", "choice", ["It gives us milk", "It starts with C", "Found on a farm"], 45, ["Dog", "Cow", "Cat", "Pig"]),
  puzzle("B-G-015", "gk", "beginner", 2, "What is frozen water called?", "Ice", "choice", ["Found in your freezer", "It starts with I", "Very cold and solid"], 45, ["Steam", "Ice", "Cloud", "Rain"]),
  puzzle("B-G-016", "gk", "beginner", 2, "What is the opposite of \"up\"?", "Down", "choice", ["Gravity pulls things this way", "It starts with D", "Opposite direction of the sky"], 45, ["Left", "Down", "Right", "Over"]),
];

const INTERMEDIATE_MATH: Puzzle[] = [
  puzzle("I-M-001", "math", "intermediate", 3, "What is 23 + 47?", "70", "number", ["20 + 40 = 60, 3 + 7 = 10", "It is a round number", "It is between 60 and 80"], 60),
  puzzle("I-M-002", "math", "intermediate", 3, "What is 56 - 29?", "27", "number", ["56 - 30 = 26, then add 1 back", "It is an odd number", "It is in the 20s"], 60),
  puzzle("I-M-003", "math", "intermediate", 3, "What is 8 x 7?", "56", "number", ["8 x 7 = 7 x 8", "It is an even number", "It is in the 50s"], 60),
  puzzle("I-M-004", "math", "intermediate", 3, "What is 72 / 9?", "8", "number", ["9 x 8 = 72", "It is a single digit", "It is an even number"], 60),
  puzzle("I-M-005", "math", "intermediate", 3, "What is 45 + 38?", "83", "number", ["45 + 35 = 80, then add 3", "It is an odd number", "It is in the 80s"], 60),
  puzzle("I-M-006", "math", "intermediate", 4, "What is 9 x 6?", "54", "number", ["9 x 6 = 6 x 9", "It is an even number", "It is in the 50s"], 60),
  puzzle("I-M-007", "math", "intermediate", 4, "What is 100 - 37?", "63", "number", ["100 - 40 = 60, then add 3", "It is an odd number", "It is in the 60s"], 60),
  puzzle("I-M-008", "math", "intermediate", 3, "What is 12 x 5?", "60", "number", ["12 x 5 = 6 x 10", "It is a round number", "Same as seconds in a minute"], 60),
  puzzle("I-M-009", "math", "intermediate", 4, "What is 67 + 55?", "122", "number", ["67 + 50 = 117, then add 5", "It is more than 120", "It is an even number"], 60),
  puzzle("I-M-010", "math", "intermediate", 4, "What is 11 x 11?", "121", "number", ["It is a palindrome number", "It is an odd number", "11 squared"], 60),
  puzzle("I-M-011", "math", "intermediate", 4, "What is 150 - 78?", "72", "number", ["150 - 80 = 70, then add 2", "It is an even number", "It is in the 70s"], 60),
  puzzle("I-M-012", "math", "intermediate", 3, "What is 6 x 8?", "48", "number", ["6 eights or 8 sixes", "It is an even number", "It is in the 40s"], 60),
  puzzle("I-M-013", "math", "intermediate", 4, "What is 96 / 8?", "12", "number", ["8 x 12 = 96", "It is a dozen", "It is an even number"], 60),
  puzzle("I-M-014", "math", "intermediate", 4, "What is 35 + 65?", "100", "number", ["35 + 65 = 100", "It is a round number", "One hundred"], 75),
  puzzle("I-M-015", "math", "intermediate", 3, "What is 70 - 7?", "63", "number", ["7 x 9 = 63", "It is an odd number", "It is in the 60s"], 60),
];

const INTERMEDIATE_VOCAB: Puzzle[] = [
  puzzle("I-V-001", "vocabulary", "intermediate", 3, "What is a synonym for \"clever\"?", "Smart", "choice", ["A student who scores well is this", "It starts with S", "Phone + this word = smartphone"], 45, ["Foolish", "Smart", "Weak", "Shy"]),
  puzzle("I-V-002", "vocabulary", "intermediate", 3, "What is the opposite of \"generous\"?", "Stingy", "choice", ["Someone who never shares is this", "It starts with S", "Opposite of giving"], 45, ["Kind", "Stingy", "Tall", "Smart"]),
  puzzle("I-V-003", "vocabulary", "intermediate", 3, "What is a synonym for \"enormous\"?", "Huge", "choice", ["A whale is this", "It starts with H", "Very very big"], 45, ["Tiny", "Huge", "Fast", "Slow"]),
  puzzle("I-V-004", "vocabulary", "intermediate", 4, "What is the opposite of \"ancient\"?", "Modern", "choice", ["New technology is this", "It starts with M", "Today's style is this"], 45, ["Old", "Modern", "Heavy", "Tiny"]),
  puzzle("I-V-005", "vocabulary", "intermediate", 3, "What is the opposite of \"difficult\"?", "Easy", "choice", ["A tough exam is not this", "It starts with E", "Opposite of hard"], 45, ["Easy", "Hard", "Soft", "Light"]),
  puzzle("I-V-006", "vocabulary", "intermediate", 4, "What is the opposite of \"temporary\"?", "Permanent", "choice", ["Something that lasts forever", "It starts with P", "A marker cannot be erased"], 45, ["Brief", "Permanent", "Quick", "Fragile"]),
  puzzle("I-V-007", "vocabulary", "intermediate", 3, "What is a synonym for \"cautious\"?", "Careful", "choice", ["Look both ways before crossing", "It starts with C", "Take care"], 45, ["Reckless", "Careful", "Bold", "Wild"]),
  puzzle("I-V-008", "vocabulary", "intermediate", 4, "What is the opposite of \"expand\"?", "Shrink", "choice", ["Clothes in hot water may do this", "It starts with S", "Get smaller"], 45, ["Grow", "Shrink", "Float", "Melt"]),
  puzzle("I-V-009", "vocabulary", "intermediate", 3, "What is a synonym for \"repair\"?", "Fix", "choice", ["A mechanic can do this", "It starts with F", "Mend something"], 45, ["Break", "Fix", "Lose", "Throw"]),
  puzzle("I-V-010", "vocabulary", "intermediate", 4, "What is the opposite of \"rigid\"?", "Flexible", "choice", ["A gymnast is this", "It starts with F", "Bendy and stretchy"], 45, ["Stiff", "Flexible", "Hard", "Tight"]),
];

const INTERMEDIATE_GK: Puzzle[] = [
  puzzle("I-G-001", "gk", "intermediate", 3, "What is the capital of France?", "Paris", "choice", ["The Eiffel Tower is here", "It starts with P", "City of Love"], 45, ["London", "Paris", "Berlin", "Rome"]),
  puzzle("I-G-002", "gk", "intermediate", 3, "Which planet is closest to the Sun?", "Mercury", "choice", ["Named after a Roman messenger god", "It starts with M", "Also a liquid metal"], 45, ["Venus", "Mercury", "Mars", "Earth"]),
  puzzle("I-G-003", "gk", "intermediate", 3, "How many sides does a hexagon have?", "6", "number", ["Hex is related to six", "More than 5, less than 7", "Honeycombs are this shape"], 45),
  puzzle("I-G-004", "gk", "intermediate", 4, "What is the chemical symbol for gold?", "Au", "choice", ["From the Latin word aurum", "It is two letters", "Starts with A"], 45, ["Go", "Au", "Gd", "Ag"]),
  puzzle("I-G-005", "gk", "intermediate", 4, "Which organ pumps blood through the body?", "Heart", "choice", ["It beats about 100,000 times a day", "It starts with H", "It is in your chest"], 45, ["Brain", "Heart", "Lungs", "Liver"]),
  puzzle("I-G-006", "gk", "intermediate", 3, "What is the hardest natural substance?", "Diamond", "choice", ["It is a precious gemstone", "It starts with D", "Made of pure carbon"], 45, ["Gold", "Diamond", "Iron", "Quartz"]),
  puzzle("I-G-007", "gk", "intermediate", 4, "How many players are on a soccer team on the field?", "11", "number", ["One is the goalkeeper", "It is an odd number", "Between 10 and 12"], 45),
  puzzle("I-G-008", "gk", "intermediate", 3, "Which continent is Egypt in?", "Africa", "choice", ["The Nile River is on this continent", "It starts with A", "Sahara Desert is here"], 45, ["Asia", "Africa", "Europe", "America"]),
  puzzle("I-G-009", "gk", "intermediate", 3, "What is the boiling point of water in Celsius?", "100", "number", ["It is a round number", "One hundred", "Freezing is 0, boiling is this"], 60),
  puzzle("I-G-010", "gk", "intermediate", 4, "Who painted the Mona Lisa?", "Leonardo da Vinci", "choice", ["Italian Renaissance artist", "His first name is Leonardo", "He also designed flying machines"], 45, ["Picasso", "Leonardo da Vinci", "Van Gogh", "Michelangelo"]),
  puzzle("I-G-011", "gk", "intermediate", 3, "What is the largest planet in our solar system?", "Jupiter", "choice", ["Named after king of Roman gods", "It starts with J", "It has a Great Red Spot"], 45, ["Saturn", "Jupiter", "Neptune", "Uranus"]),
  puzzle("I-G-012", "gk", "intermediate", 4, "How many bones does an adult human have?", "206", "number", ["More than 200", "Less than 210", "200 + 6"], 60),
  puzzle("I-G-013", "gk", "intermediate", 3, "What is the capital of India?", "New Delhi", "choice", ["Not Mumbai", "It has Delhi in the name", "Two-word capital"], 45, ["Mumbai", "New Delhi", "Kolkata", "Chennai"]),
  puzzle("I-G-014", "gk", "intermediate", 3, "Which planet is known as the Red Planet?", "Mars", "choice", ["Named after Roman god of war", "It starts with M", "Fourth planet from the Sun"], 45, ["Venus", "Mars", "Jupiter", "Saturn"]),
  puzzle("I-G-015", "gk", "intermediate", 4, "What gas do plants absorb from the air?", "Carbon Dioxide", "choice", ["CO2 is its formula", "We breathe it out", "Plants use it for photosynthesis"], 45, ["Oxygen", "Carbon Dioxide", "Nitrogen", "Hydrogen"]),
  puzzle("I-G-016", "gk", "intermediate", 3, "What is the largest ocean?", "Pacific", "choice", ["It borders Asia and the Americas", "It starts with P", "Named meaning peaceful"], 45, ["Atlantic", "Pacific", "Indian", "Arctic"]),
  puzzle("I-G-017", "gk", "intermediate", 4, "What is the smallest prime number?", "2", "number", ["1 is not prime", "It is an even number", "The only even prime number"], 45),
  puzzle("I-G-018", "gk", "intermediate", 4, "What is the chemical symbol for water?", "H2O", "choice", ["Two hydrogen and one oxygen", "H for hydrogen", "Most common liquid on Earth"], 45, ["CO2", "H2O", "O2", "NaCl"]),
];

const MEDIUM_MATH: Puzzle[] = [
  puzzle("M-M-001", "math", "medium", 5, "What is 24 x 15?", "360", "number", ["24 x 10 = 240, 24 x 5 = 120", "Add 240 + 120", "Same as degrees in a circle"], 90),
  puzzle("M-M-002", "math", "medium", 6, "What is the next number: 2, 6, 18, 54, ?", "162", "number", ["Each number is multiplied by 3", "The pattern is x3", "54 x 3"], 90),
  puzzle("M-M-003", "math", "medium", 5, "What is 256 / 16?", "16", "number", ["16 x 16 = 256", "It is a perfect square", "4 x 4"], 90),
  puzzle("M-M-004", "math", "medium", 5, "What is 13 x 12?", "156", "number", ["13 x 10 = 130, 13 x 2 = 26", "Add 130 + 26", "It is even"], 90),
  puzzle("M-M-005", "math", "medium", 5, "What is 1000 - 387?", "613", "number", ["1000 - 400 = 600, then add 13", "It is an odd number", "It is in the 600s"], 90),
  puzzle("M-M-006", "math", "medium", 7, "What is the square root of 144?", "12", "number", ["12 x 12 = 144", "It is a dozen", "It is an even number"], 90),
  puzzle("M-M-007", "math", "medium", 6, "What is the next number: 1, 2, 3, 5, 8, ?", "13", "number", ["Each number is the sum of the previous two", "5 + 8", "This is the Fibonacci sequence"], 90),
  puzzle("M-M-008", "math", "medium", 5, "What is 15% of 200?", "30", "number", ["10% of 200 = 20, 5% of 200 = 10", "Add 20 + 10", "It is a round number"], 90),
  puzzle("M-M-009", "math", "medium", 6, "What is 17 x 6?", "102", "number", ["17 x 5 = 85, then add 17", "It is just above 100", "It is even"], 90),
  puzzle("M-M-010", "math", "medium", 5, "What is 3^4 (3 to the power of 4)?", "81", "number", ["3 x 3 = 9, then 9 x 9 = 81", "It is an odd number", "It is in the 80s"], 90),
  puzzle("M-M-011", "math", "medium", 7, "What is the next: 100, 81, 64, 49, ?", "36", "number", ["These are perfect squares counting down", "10, 9, 8, 7, then 6", "6 x 6"], 90),
  puzzle("M-M-012", "math", "medium", 7, "What is 48 x 25?", "1200", "number", ["48 x 25 = 48 x 100 / 4", "It has two zeros at the end", "It is 1200"], 90),
  puzzle("M-M-013", "math", "medium", 6, "What is 77 + 88?", "165", "number", ["77 + 80 = 157, then add 8", "The digits add to 12", "It is odd"], 90),
  puzzle("M-M-014", "math", "medium", 6, "What is 999 - 543?", "456", "number", ["1000 - 543 = 457, subtract 1", "The digits count up", "It is even"], 90),
  puzzle("M-M-015", "math", "medium", 6, "What is 20% of 450?", "90", "number", ["10% of 450 = 45, double it", "It is a round number", "It is 90"], 90),
  puzzle("M-M-016", "math", "medium", 7, "What is 25 + 32?", "57", "number", ["25 + 30 = 55, then add 2", "It is odd", "It is in the 50s"], 90),
  puzzle("M-M-017", "math", "medium", 7, "What is 36 x 11?", "396", "number", ["36 x 10 = 360, then add 36", "It is even", "It is in the 390s"], 90),
  puzzle("M-M-018", "math", "medium", 5, "What is 12, 24, ?", "48", "number", ["Each number doubles", "The pattern is x2", "24 x 2"], 90),
  puzzle("M-M-019", "math", "medium", 7, "What is the next: 3, 6, 12, 24, ?", "48", "number", ["Each number doubles", "The pattern is x2", "24 x 2"], 90),
  puzzle("M-M-020", "math", "medium", 7, "What is the perimeter of a rectangle with length 15 and width 8?", "46", "number", ["Perimeter = 2(l + w)", "2(15 + 8)", "2 x 23"], 90),
];

const MEDIUM_VOCAB: Puzzle[] = [
  puzzle("M-V-001", "vocabulary", "medium", 5, "What is a synonym for \"ambiguous\"?", "Unclear", "choice", ["Having more than one meaning", "Not definite or certain", "Starts with U"], 60, ["Clear", "Unclear", "Bright", "Simple"]),
  puzzle("M-V-002", "vocabulary", "medium", 5, "What is the opposite of \"elaborate\"?", "Simple", "choice", ["Not complicated", "It starts with S", "KISS means keep it this"], 60, ["Complex", "Simple", "Fancy", "Ornate"]),
  puzzle("M-V-003", "vocabulary", "medium", 5, "What is a synonym for \"diligent\"?", "Hardworking", "choice", ["Someone who puts in great effort", "It starts with H", "Two words combined"], 60, ["Lazy", "Hardworking", "Clever", "Calm"]),
  puzzle("M-V-004", "vocabulary", "medium", 6, "What does \"inevitable\" mean?", "Certain to happen", "choice", ["Cannot be avoided", "It will definitely occur", "Think of sunrise"], 60, ["Unlikely", "Certain to happen", "Impossible", "Mysterious"]),
  puzzle("M-V-005", "vocabulary", "medium", 6, "What is the opposite of \"abundant\"?", "Scarce", "choice", ["Not enough", "In short supply", "Rare and hard to find"], 60, ["Plenty", "Scarce", "Heavy", "Dense"]),
  puzzle("M-V-006", "vocabulary", "medium", 5, "What is a synonym for \"tranquil\"?", "Peaceful", "choice", ["A calm lake is this", "It starts with P", "Serene and undisturbed"], 60, ["Noisy", "Peaceful", "Bright", "Dark"]),
  puzzle("M-V-007", "vocabulary", "medium", 7, "What does \"benevolent\" mean?", "Kind and generous", "choice", ["A person who helps others selflessly", "Bene is Latin for good", "Charitable"], 60, ["Cruel", "Kind and generous", "Wealthy", "Powerful"]),
  puzzle("M-V-008", "vocabulary", "medium", 6, "What is the opposite of \"verbose\"?", "Concise", "choice", ["Using few words to express meaning", "It starts with C", "Brief and to the point"], 60, ["Wordy", "Concise", "Loud", "Dull"]),
  puzzle("M-V-009", "vocabulary", "medium", 6, "What does \"resilient\" mean?", "Tough", "choice", ["Able to recover from difficulties", "It starts with T", "Strong and durable"], 60, ["Weak", "Tough", "Gentle", "Timid"]),
  puzzle("M-V-010", "vocabulary", "medium", 7, "What does \"pragmatic\" mean?", "Practical", "choice", ["Dealing with things realistically", "It starts with P", "Opposite of idealistic"], 60, ["Dreamy", "Practical", "Emotional", "Artistic"]),
];

const MEDIUM_GK: Puzzle[] = [
  puzzle("M-G-001", "gk", "medium", 6, "What is the speed of light approximately in km/s?", "300000", "number", ["It is about 3 x 10^5 km/s", "Three hundred thousand", "299,792 rounded up"], 60),
  puzzle("M-G-002", "gk", "medium", 5, "Which element has the atomic number 1?", "Hydrogen", "choice", ["It is the lightest element", "It starts with H", "Water is made of this and oxygen"], 60, ["Helium", "Hydrogen", "Oxygen", "Carbon"]),
  puzzle("M-G-003", "gk", "medium", 5, "In which year did World War II end?", "1945", "number", ["It was in the 1940s", "After 1944", "19 followed by 45"], 60),
  puzzle("M-G-004", "gk", "medium", 5, "What is the powerhouse of the cell?", "Mitochondria", "choice", ["It produces energy ATP", "Famous biology meme answer", "Starts with M"], 60, ["Nucleus", "Mitochondria", "Ribosome", "Golgi Body"]),
  puzzle("M-G-005", "gk", "medium", 6, "Which country has the most people?", "India", "choice", ["It surpassed China recently", "It starts with I", "South Asian subcontinent"], 60, ["China", "India", "USA", "Indonesia"]),
  puzzle("M-G-006", "gk", "medium", 5, "What is the longest river in the world?", "Nile", "choice", ["It flows through Egypt", "It starts with N", "About 6,650 km long"], 60, ["Amazon", "Nile", "Yangtze", "Mississippi"]),
  puzzle("M-G-007", "gk", "medium", 7, "What is the formula for the area of a circle?", "pi r squared", "choice", ["It uses pi and the radius", "The radius is squared", "pi times radius radius"], 60, ["2pi r", "pi r squared", "pi d", "r squared"]),
  puzzle("M-G-008", "gk", "medium", 6, "Which planet has the most moons?", "Saturn", "choice", ["It has famous rings", "It starts with S", "Over 140 confirmed moons"], 60, ["Saturn", "Uranus", "Neptune", "Jupiter"]),
  puzzle("M-G-009", "gk", "medium", 6, "What is the chemical formula for table salt?", "NaCl", "choice", ["Sodium + chlorine", "Na is sodium", "Two-element compound"], 60, ["NaCl", "KCl", "CaCl2", "MgCl2"]),
  puzzle("M-G-010", "gk", "medium", 6, "How many chromosomes do humans have?", "46", "number", ["23 pairs", "It is an even number in the 40s", "23 x 2"], 60),
  puzzle("M-G-011", "gk", "medium", 5, "What is the tallest mountain in the world?", "Mount Everest", "choice", ["It is in the Himalayas", "Named after a British surveyor", "8849 meters tall"], 60, ["K2", "Mount Everest", "Kangchenjunga", "Kilimanjaro"]),
  puzzle("M-G-012", "gk", "medium", 6, "Which gas makes up most of Earth's atmosphere?", "Nitrogen", "choice", ["About 78 percent of the atmosphere", "It starts with N", "Not what we breathe, but most abundant"], 60, ["Oxygen", "Nitrogen", "Carbon Dioxide", "Argon"]),
  puzzle("M-G-013", "gk", "medium", 7, "What does DNA stand for?", "Deoxyribonucleic Acid", "choice", ["It carries genetic information", "Deoxy means lacking oxygen", "The A stands for acid"], 60, ["Deoxyribonucleic Acid", "Dioxyribonucleic Acid", "Dynamic Nuclear Acid", "Digital Nucleic Acid"]),
  puzzle("M-G-014", "gk", "medium", 5, "Who wrote Romeo and Juliet?", "Shakespeare", "choice", ["English playwright from Stratford", "He lived in the 1600s", "Wrote Hamlet too"], 60, ["Dickens", "Shakespeare", "Austen", "Twain"]),
  puzzle("M-G-015", "gk", "medium", 6, "Which country is known as the Land of the Rising Sun?", "Japan", "choice", ["Its flag has a red circle", "Capital is Tokyo", "East Asian island nation"], 60, ["China", "Japan", "Korea", "India"]),
];

const HEAVY_MATH: Puzzle[] = [
  puzzle("H-M-001", "math", "heavy", 8, "What is 37 x 43?", "1591", "number", ["37 x 40 = 1480, 37 x 3 = 111", "Add 1480 + 111", "It is an odd number in the 1500s"], 120),
  puzzle("H-M-002", "math", "heavy", 8, "What is the next: 1, 4, 9, 16, 25, 36, ?", "49", "number", ["These are perfect squares", "7 squared", "The next square after 36"], 120),
  puzzle("H-M-003", "math", "heavy", 8, "If 3x + 7 = 22, what is x?", "5", "number", ["Subtract 7 from both sides first", "3x = 15", "Divide by 3"], 120),
  puzzle("H-M-004", "math", "heavy", 9, "What is 2 to the power of 8?", "256", "number", ["2^4 = 16, then 16 x 16", "Common number in computing", "It is even"], 120),
  puzzle("H-M-005", "math", "heavy", 9, "What is the sum of all angles in a pentagon?", "540", "number", ["Formula: (n - 2) x 180", "Pentagon has 5 sides", "3 x 180"], 120),
  puzzle("H-M-006", "math", "heavy", 8, "What is the GCD of 48 and 36?", "12", "number", ["List factors of both numbers", "48 = 2 x 2 x 2 x 2 x 3", "36 = 2 x 2 x 3 x 3"], 120),
  puzzle("H-M-007", "math", "heavy", 9, "What is 17 squared?", "289", "number", ["Use (a + b)^2", "17 x 17", "It is an odd number"], 120),
  puzzle("H-M-008", "math", "heavy", 8, "If y = 2x + 3 and x = 4, what is y?", "11", "number", ["Substitute x = 4", "y = 2(4) + 3", "8 + 3"], 120),
  puzzle("H-M-009", "math", "heavy", 9, "What is the LCM of 12 and 18?", "36", "number", ["12 = 2 x 2 x 3, 18 = 2 x 3 x 3", "Take the maximum power of each prime", "2^2 x 3^2"], 120),
  puzzle("H-M-010", "math", "heavy", 9, "Solve: 5x - 3 = 2x + 12. What is x?", "5", "number", ["Move x terms to one side", "3x = 15", "Divide by 3"], 120),
  puzzle("H-M-011", "math", "heavy", 8, "Area of triangle with base 14 and height 9?", "63", "number", ["Area = 1/2 x base x height", "14 x 9 = 126", "Half of 126"], 120),
  puzzle("H-M-012", "math", "heavy", 10, "What is 15 factorial divided by 14 factorial?", "15", "number", ["All factors cancel except 15", "Factorial division shortcut", "It is a teen number"], 120),
  puzzle("H-M-013", "math", "heavy", 8, "What is square root of 196?", "14", "number", ["14 x 14 = 196", "It is even", "It is a teen number"], 120),
  puzzle("H-M-014", "math", "heavy", 10, "What is the sum of interior angles of an octagon?", "1080", "number", ["Formula: (n - 2) x 180", "Octagon has 8 sides", "6 x 180"], 120),
  puzzle("H-M-015", "math", "heavy", 8, "What is 999 x 999 + 999?", "999000", "number", ["Factor out 999", "999(999 + 1) = 999 x 1000", "Almost a million"], 120),
  puzzle("H-M-016", "math", "heavy", 10, "What is log2(1024)?", "10", "number", ["2 raised to what power equals 1024?", "2^10 = 1024", "Same as bits in a kilobyte"], 120),
  puzzle("H-M-017", "math", "heavy", 8, "Triangle sides 3, 4, 5 - what is its area?", "6", "number", ["This is a right triangle", "Area = 1/2 x 3 x 4", "It is a single digit"], 120),
  puzzle("H-M-018", "math", "heavy", 9, "If 2x = 64, what is x?", "32", "number", ["Divide both sides by 2", "2 x 32 = 64", "It is a power of 2"], 120),
  puzzle("H-M-019", "math", "heavy", 9, "What is 23 x 99?", "2277", "number", ["23 x 100 = 2300, subtract 23", "2300 - 23", "It is odd"], 120),
  puzzle("H-M-020", "math", "heavy", 9, "How many primes between 1 and 30?", "10", "number", ["2, 3, 5, 7, 11, 13, ...", "Don't forget 17, 19, 23, 29", "It is a round number"], 120),
];

const HEAVY_VOCAB: Puzzle[] = [
  puzzle("H-V-001", "vocabulary", "heavy", 8, "What does \"ephemeral\" mean?", "Short-lived", "choice", ["Like a butterfly's life", "Lasting for a very brief time", "Opposite of permanent"], 60, ["Eternal", "Short-lived", "Mysterious", "Beautiful"]),
  puzzle("H-V-002", "vocabulary", "heavy", 8, "What is a synonym for \"ubiquitous\"?", "Everywhere", "choice", ["Found in all places", "Smartphones are this", "Omnipresent"], 60, ["Rare", "Everywhere", "Hidden", "Ancient"]),
  puzzle("H-V-003", "vocabulary", "heavy", 9, "What is the opposite of \"loquacious\"?", "Taciturn", "choice", ["Someone who speaks very little", "It starts with T", "Reserved and quiet"], 60, ["Talkative", "Taciturn", "Friendly", "Clever"]),
  puzzle("H-V-004", "vocabulary", "heavy", 8, "What does \"serendipity\" mean?", "Happy accident", "choice", ["Finding something good by chance", "An unexpected fortunate discovery", "Like finding money"], 60, ["Bad luck", "Happy accident", "Hard work", "Intelligence"]),
  puzzle("H-V-005", "vocabulary", "heavy", 8, "What is a synonym for \"obstinate\"?", "Stubborn", "choice", ["Refusing to change one's mind", "It starts with S", "A mule is known for being this"], 60, ["Flexible", "Stubborn", "Gentle", "Clever"]),
  puzzle("H-V-006", "vocabulary", "heavy", 9, "What does \"cacophony\" mean?", "Harsh mixture of sounds", "choice", ["Opposite of harmony", "Caco means bad in Greek", "Traffic noise is this"], 60, ["Beautiful music", "Harsh mixture of sounds", "Silence", "Rhythm"]),
  puzzle("H-V-007", "vocabulary", "heavy", 9, "What is the opposite of \"prolific\"?", "Unproductive", "choice", ["Not producing much output", "It starts with U", "Opposite of fruitful"], 60, ["Creative", "Unproductive", "Famous", "Talented"]),
  puzzle("H-V-008", "vocabulary", "heavy", 10, "What does \"sycophant\" mean?", "Flatterer", "choice", ["Praises to gain advantage", "A yes-man", "Insincere admirer"], 60, ["Leader", "Flatterer", "Critic", "Teacher"]),
  puzzle("H-V-009", "vocabulary", "heavy", 9, "What is a synonym for \"ameliorate\"?", "Improve", "choice", ["To make something better", "It starts with I", "Enhance or upgrade"], 60, ["Worsen", "Improve", "Measure", "Destroy"]),
  puzzle("H-V-010", "vocabulary", "heavy", 10, "What does \"perfunctory\" mean?", "Done without care", "choice", ["Going through the motions", "Lacking effort or interest", "A half-hearted attempt"], 60, ["Perfect", "Done without care", "Thorough", "Enthusiastic"]),
  puzzle("H-V-011", "vocabulary", "heavy", 9, "What is the opposite of \"altruistic\"?", "Selfish", "choice", ["Caring only about oneself", "It starts with S", "Opposite of selfless"], 60, ["Generous", "Selfish", "Brave", "Wise"]),
  puzzle("H-V-012", "vocabulary", "heavy", 8, "What does \"enigma\" mean?", "Mystery", "choice", ["Something puzzling or hard to understand", "It starts with M", "A riddle or puzzle"], 60, ["Answer", "Mystery", "Story", "Fact"]),
  puzzle("H-V-013", "vocabulary", "heavy", 8, "What is a synonym for \"recalcitrant\"?", "Defiant", "choice", ["Stubbornly resistant to authority", "Rebellious", "Refusing to obey rules"], 60, ["Obedient", "Defiant", "Careful", "Peaceful"]),
  puzzle("H-V-014", "vocabulary", "heavy", 9, "What does \"juxtapose\" mean?", "Place side by side", "choice", ["To compare by placing next to each other", "Juxta means near", "Art technique for contrast"], 60, ["Hide away", "Place side by side", "Break apart", "Move quickly"]),
  puzzle("H-V-015", "vocabulary", "heavy", 8, "What is the opposite of \"gregarious\"?", "Introverted", "choice", ["Preferring to be alone", "Not sociable", "Starts with I"], 60, ["Social", "Introverted", "Happy", "Loud"]),
  puzzle("H-V-016", "vocabulary", "heavy", 9, "What does \"acrimonious\" mean?", "Bitter and angry", "choice", ["Full of resentment", "Harsh in tone", "An acrimonious divorce"], 60, ["Happy", "Bitter and angry", "Peaceful", "Curious"]),
];

const HEAVY_GK: Puzzle[] = [
  puzzle("H-G-001", "gk", "heavy", 9, "What is Avogadro's number approximately?", "6.022 x 10^23", "choice", ["Number of particles in one mole", "It starts with 6.022", "Named after an Italian scientist"], 60, ["6.022 x 10^23", "3.14 x 10^8", "1.602 x 10^19", "9.81 x 10^2"]),
  puzzle("H-G-002", "gk", "heavy", 8, "Which programming language was created by Guido van Rossum?", "Python", "choice", ["Named after a comedy group", "It starts with P", "Popular for AI and data science"], 60, ["Python", "Java", "Ruby", "C++"]),
  puzzle("H-G-003", "gk", "heavy", 8, "What is the SI unit of electric current?", "Ampere", "choice", ["Named after a French physicist", "It starts with A", "Often abbreviated as A"], 60, ["Volt", "Ampere", "Ohm", "Watt"]),
  puzzle("H-G-004", "gk", "heavy", 8, "In which year was the first moon landing?", "1969", "number", ["It was in the 1960s", "Apollo 11 mission", "Neil Armstrong walked on the moon"], 60),
  puzzle("H-G-005", "gk", "heavy", 8, "What is the most abundant element in the universe?", "Hydrogen", "choice", ["It starts with H", "Atomic number 1", "Stars are mostly made of it"], 60, ["Helium", "Hydrogen", "Oxygen", "Carbon"]),
  puzzle("H-G-006", "gk", "heavy", 8, "What is the capital of Australia?", "Canberra", "choice", ["It is not Sydney or Melbourne", "It starts with C", "Purpose-built capital city"], 60, ["Sydney", "Canberra", "Melbourne", "Brisbane"]),
  puzzle("H-G-007", "gk", "heavy", 9, "Who developed the theory of general relativity?", "Albert Einstein", "choice", ["E = mc^2 physicist", "German-born physicist", "Famous for wild hair"], 60, ["Isaac Newton", "Albert Einstein", "Niels Bohr", "Max Planck"]),
  puzzle("H-G-008", "gk", "heavy", 8, "What is the smallest country by area?", "Vatican City", "choice", ["Located inside Rome, Italy", "Home of the Pope", "Only 0.44 km2"], 60, ["Monaco", "Vatican City", "San Marino", "Liechtenstein"]),
  puzzle("H-G-009", "gk", "heavy", 10, "Half-life of Carbon-14 in years (approx)?", "5730", "number", ["Used in radiocarbon dating", "About 5,700 years", "Between 5000 and 6000"], 90),
  puzzle("H-G-010", "gk", "heavy", 8, "Which blood type is the universal donor?", "O negative", "choice", ["Can be given to anyone", "It is type O", "The negative Rh factor version"], 60, ["A positive", "O negative", "AB positive", "B negative"]),
  puzzle("H-G-011", "gk", "heavy", 8, "What is the Pythagorean theorem?", "a^2 + b^2 = c^2", "choice", ["Relates sides of a right triangle", "Involves squares of the sides", "Named after a Greek mathematician"], 60, ["a + b = c", "a^2 + b^2 = c^2", "a - b = c", "2a + 2b = c"]),
  puzzle("H-G-012", "gk", "heavy", 8, "What is the currency of Japan?", "Yen", "choice", ["Symbol is Y with two lines", "It starts with Y", "Three-letter word"], 60, ["Won", "Yen", "Yuan", "Rupee"]),
  puzzle("H-G-013", "gk", "heavy", 9, "How many bits are in a byte?", "8", "number", ["Basic unit of computer memory", "It is a single digit", "2^3"], 60),
  puzzle("H-G-014", "gk", "heavy", 9, "Speed of sound in air (approx m/s)?", "343", "number", ["About 340 m/s at sea level", "Between 340 and 350", "Mach 1"], 60),
  puzzle("H-G-015", "gk", "heavy", 8, "Who wrote Animal Farm?", "George Orwell", "choice", ["Also wrote 1984", "Real name Eric Arthur Blair", "First name is George"], 60, ["Aldous Huxley", "George Orwell", "Ray Bradbury", "H.G. Wells"]),
  puzzle("H-G-016", "gk", "heavy", 9, "What is the unit of electrical resistance?", "Ohm", "choice", ["Named after Georg Simon Ohm", "Symbol is omega", "V = IR, R is measured in this"], 60, ["Volt", "Ohm", "Watt", "Ampere"]),
  puzzle("H-G-017", "gk", "heavy", 9, "What is the freezing point of water in Fahrenheit?", "32", "number", ["Celsius is 0", "Between 30 and 35", "Famous temperature number"], 60),
  puzzle("H-G-018", "gk", "heavy", 8, "Which element has the symbol Fe?", "Iron", "choice", ["From Latin ferrum", "It is a common metal", "Magnets attract it"], 60, ["Fluorine", "Iron", "Francium", "Fermium"]),
  puzzle("H-G-019", "gk", "heavy", 10, "What is the approximate value of pi to 4 decimal places?", "3.1416", "choice", ["Circle constant", "Starts with 3.14", "It is 3.14159 rounded"], 60, ["3.1416", "3.1459", "3.1592", "3.1428"]),
  puzzle("H-G-020", "gk", "heavy", 10, "What force keeps planets in orbit?", "Gravity", "choice", ["Newton studied this", "Every mass attracts every other mass", "F = Gm1m2/r2"], 60, ["Magnetism", "Gravity", "Friction", "Nuclear Force"]),
  puzzle("H-G-021", "gk", "heavy", 9, "What is the boiling point of water in Kelvin?", "373", "number", ["100C + 273", "Between 370 and 380", "Kelvin scale"], 60),
  puzzle("H-G-022", "gk", "heavy", 8, "Which planet is tilted on its side?", "Uranus", "choice", ["Its axis is tilted 98 degrees", "Seventh planet from the Sun", "Starts with U"], 60, ["Neptune", "Uranus", "Saturn", "Jupiter"]),
];

export const ALL_PUZZLES: Puzzle[] = [
  ...BEGINNER_MATH,
  ...BEGINNER_VOCAB,
  ...BEGINNER_GK,
  ...INTERMEDIATE_MATH,
  ...INTERMEDIATE_VOCAB,
  ...INTERMEDIATE_GK,
  ...MEDIUM_MATH,
  ...MEDIUM_VOCAB,
  ...MEDIUM_GK,
  ...HEAVY_MATH,
  ...HEAVY_VOCAB,
  ...HEAVY_GK,
];

export function difficultyToLevel(d: number): Puzzle["level"][] {
  if (d <= 2) return ["beginner"];
  if (d <= 4) return ["beginner", "intermediate"];
  if (d <= 7) return ["intermediate", "medium"];
  return ["medium", "heavy"];
}

export function pickRandomPuzzles(
  count: number,
  subjects: string[],
  difficulty: number,
  excludeIds: string[] = []
): Puzzle[] {
  const levels = difficultyToLevel(difficulty);
  const pool = ALL_PUZZLES.filter(
    (p) =>
      levels.indexOf(p.level) !== -1 &&
      subjects.indexOf(p.subject) !== -1 &&
      excludeIds.indexOf(p.id) === -1
  );

  const shuffled = pool.sort(() => Math.random() - 0.5);

  const picked: Puzzle[] = [];
  const usedSubjects: Record<string, number> = {};

  for (const puzzleItem of shuffled) {
    if (picked.length >= count) break;
    const subjectCount = usedSubjects[puzzleItem.subject] || 0;
    const maxPerSubject = Math.ceil(count / subjects.length);
    if (subjectCount < maxPerSubject) {
      picked.push(puzzleItem);
      usedSubjects[puzzleItem.subject] = subjectCount + 1;
    }
  }

  if (picked.length < count) {
    for (const puzzleItem of shuffled) {
      if (picked.length >= count) break;
      if (picked.indexOf(puzzleItem) === -1) {
        picked.push(puzzleItem);
      }
    }
  }

  return picked.sort(() => Math.random() - 0.5);
}

export const HINT_PENALTY_SECONDS = 30;
export const MAX_HINTS_PER_PUZZLE = 3;
