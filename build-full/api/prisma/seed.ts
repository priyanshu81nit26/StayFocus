import { PrismaClient } from "@prisma/client";

const prisma = new PrismaClient();

async function seed() {
  console.log("Seeding challenge bank...");

  const questions = [
    { subject: "math", difficulty: 1, question: "What is 5 + 3?", answer: "8", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 1, question: "What is 12 - 4?", answer: "8", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 2, question: "What is 7 x 6?", answer: "42", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 2, question: "What is 15 + 28?", answer: "43", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 3, question: "What is 144 / 12?", answer: "12", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 3, question: "What is 23 x 4?", answer: "92", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 4, question: "What comes next: 2, 6, 18, 54, ?", answer: "162", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 5, question: "What is 17 x 13?", answer: "221", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 6, question: "What is the square root of 225?", answer: "15", options: [], inputType: "number", hints: [] },
    { subject: "math", difficulty: 7, question: "What is (15 + 7) x 3 - 10?", answer: "56", options: [], inputType: "number", hints: [] },
    { subject: "vocabulary", difficulty: 2, question: "What is a synonym for happy?", answer: "Joyful", options: ["Sad", "Joyful", "Angry", "Tired"], inputType: "choice", hints: [] },
    { subject: "vocabulary", difficulty: 3, question: "What is the antonym of generous?", answer: "Stingy", options: ["Kind", "Stingy", "Helpful", "Giving"], inputType: "choice", hints: [] },
    { subject: "gk", difficulty: 2, question: "What is the capital of India?", answer: "New Delhi", options: ["Mumbai", "New Delhi", "Kolkata", "Chennai"], inputType: "choice", hints: [] },
    { subject: "gk", difficulty: 3, question: "Which planet is closest to the Sun?", answer: "Mercury", options: ["Venus", "Mercury", "Mars", "Earth"], inputType: "choice", hints: [] },
    { subject: "gk", difficulty: 3, question: "What gas do plants absorb?", answer: "Carbon Dioxide", options: ["Oxygen", "Carbon Dioxide", "Nitrogen", "Hydrogen"], inputType: "choice", hints: [] },
  ];

  for (const q of questions) {
    await prisma.challenge.create({ data: q });
  }

  console.log(`Seeded ${questions.length} challenges`);
}

seed()
  .catch(console.error)
  .finally(() => prisma.$disconnect());
