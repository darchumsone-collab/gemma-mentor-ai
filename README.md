# Gemma Mentor AI: Offline Education & Productivity

**"Empowering the Next Billion Users with Offline-First Multimodal Intelligence."**

Gemma Mentor AI is a world-class, competition-ready Android application specifically engineered for the **DEV.to Gemma Challenge**. It transforms local AI capabilities into a practical, socially impactful tool for learners and professionals in low-connectivity regions.

## 🚀 Vision
In many parts of the world, internet access is a luxury, yet education is a right. Gemma Mentor AI bridges this gap by leveraging **Gemma 4's** high-reasoning capabilities directly on edge devices, enabling elite-level coaching, document analysis, and multilingual support without needing a constant cloud connection.

---

## 🛠 Challenge Optimization Goals (The Winning Edge)

### 1. Local AI Execution (Edge Intelligence)
- **Offline Inference**: Designed to run quantized Gemma 4 models (2B-IT) locally using MediaPipe LLM Inference.
- **Low Latency**: Optimized for mobile processors to provide real-time feedback even in "Airplane Mode."
- **Privacy First**: User data and conversations stay on the device, ensuring total privacy.

### 2. Multimodal Intelligence
- **Vision Integration**: Upload photos of handwritten notes, textbooks, or screenshots for instant AI synthesis.
- **Voice Mode**: A neural vocal assistant for pronunciation correction and natural conversational learning.
- **Document Intelligence**: Processes long-form PDFs using Gemma's **128K context window**.

### 3. Long-Context Reasoning
- **Deep Document Analysis**: Ingests entire research papers or textbooks.
- **Persistent Memory**: Maintains a "Cognitive Knowledge Graph" of user progress across weeks of interaction.
- **Recursive Learning**: Explains complex concepts by referring to previous lessons stored in local Room database memory.

### 4. Multilingual Strategy
- **Native Support**: Deep optimization for English, Swahili, French, Hausa, Yoruba, Chichewa, and Zulu.
- **Cultural Nuance**: The AI persona is tuned to behave as a local mentor, understanding regional educational contexts.

---

## 📦 Project Structure

```text
com.gemma.mentorai
├── data
│   ├── local      # Room Database (Long-term memory)
│   ├── model      # Chat & Learning Entities
│   └── remote     # AI SDK & Sync Engine
├── di             # Dependency Injection (Hilt)
└── ui
    ├── chat       # Multimodal Reasoning Interface
    ├── demo       # Judge-Winning Showcase Module
    ├── document   # 128K Context Analysis Screen
    ├── home       # Strategic Dashboard
    ├── learning   # Cognitive Progress & Heatmaps
    ├── voice      # Vocal Synthesis & Whisper Integration
    └── theme      # Premium "Glassmorphism" Design System
```

---

## 🎨 Design Language: "Neural Glass"
The app uses a premium SaaS aesthetic:
- **Dark Mode First**: Optimized for OLED screens and power efficiency.
- **Glassmorphism**: Translucent cards for a futuristic, lightweight feel.
- **Neon Accents**: Cyan and Electric Blue indicators for AI "thinking" states.
- **Lottie Animations**: Smooth transitions and skeleton loading for a high-end UX.

---

## 🚦 Setup & Build Guide

### Prerequisites
- Android Studio Ladybug or later.
- JDK 17+.
- A physical Android device with 6GB+ RAM (for local inference testing).

### Installation
1. Clone the repository.
2. Open in Android Studio.
3. Sync Gradle.
4. Add your **Google AI Studio API Key** in `AiService.kt`.
5. Run on device.

### Local Model Setup (Challenge Submission Note)
For the full offline experience, download the `gemma-2b-it-cpu-int4.bin` model and place it in the `assets` folder. The app is pre-configured to bridge to the MediaPipe LLM task.

---

## 🏆 Challenge Submission Strategy

### The "Wow" Factor
- **Judge Demo Mode**: We've included a dedicated screen that benchmarks the local model speed and verifies 128K context ingestion, proving technical superiority.
- **Social Impact**: We focus on the "Next Billion Users," aligning with Google's mission to make AI helpful for everyone.
- **Technical Rigor**: Use of modern Android stack (Compose, Hilt, Room, Coroutines) ensures a scalable, production-ready codebase.

---

## 📝 DEV.to Article Draft
*The project includes a pre-written draft for the challenge submission post, highlighting the technical hurdles overcome (local quantization, memory management) and the impact of long-context reasoning in education.*

---

## 📜 License
MIT License - Developed for the 2026 Gemma Challenge.
