======= 16 de diciembre de 2026 =======

RAG: Retrieval-Augmented Generation = Recuperacion + Generacion

Doc(PDF/word) -> ETL -> txt
El txt se divide en bloques y cada bloque se convierte en un embedding vectorial (vector de características) que se almacena en una base de datos vectorial.

Para el caso de un promt:

Estructura de prompt: system prompt + user prompt, eso se transforma en un embedding vectorial y se busca en la base de datos vectorial para encontrar los bloques más relevantes.

La relacion entre el prompt y el archivo de contexto el flujo seria: la similitud entre el embedding del prompt y los embeddings de los bloques de texto. Los bloques más similares se seleccionan y se utilizan como contexto adicional para generar la respuesta.

Entonces el documentos como contexto se lo realiza una sola vez, y luego se puede reutilizar para múltiples prompts, lo que permite generar respuestas más precisas y relevantes basadas en la información contenida en los documentos.

Funcionamiento de RAG:
1. Indexación de documentos: Los documentos se procesan y se convierten en embeddings vectoriales que se almacenan en una base de datos vectorial.
2. Recuperación de información: Cuando se recibe un prompt, se genera un embedding vectorial del prompt y se busca en la base de datos vectorial para encontrar los bloques de texto más relevantes.
3. Generación de respuesta: Los bloques de texto recuperados se utilizan como contexto adicional para generar una respuesta más precisa y relevante a la consulta del usuario.

Casos de uso:
- Chatbots
- Asistentes legales/medicos
- Soporte técnico
- Analisis de documentos
- Busqueda semantica

RAG en spring AI:
- Document Readers: Carga documentos y los convierte en texto plano.
  - Contiene: content y metadata
- Document Transformers
- Embedding Models
- Vector Databases
- QuestionsAnswerAdvisor

