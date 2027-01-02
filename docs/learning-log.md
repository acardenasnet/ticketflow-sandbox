# Learning log

For each exercise, write down the key prompts and what you learned.

| Exercise | Prompt | Worked? | Why |
| --- | --- | --- | --- |
| E1 | En plan mode: "Los tickets resueltos justo a tiempo aparecen con SLA incumplido. Encuentra la causa y propón un plan" | Sí, encontró la causa; tests pendientes de ejecutar | El prompt describe el síntoma y pide causa y plan antes de editar. Causa: `isBreached` usaba `!reference.isBefore(due)`, que cuenta el límite exacto como incumplido. **Rewind:** pendiente; se hizo la primera edición en `SlaService` para practicarlo, pero aún no se ha deshecho. **`/context`:** usado para ver cuánto de la ventana ocupa la sesión y con qué, como pide el ejercicio: 57.2k de 400k (14%); mensajes 27.2k, herramientas del sistema 10.8k, skills 7k, herramientas MCP 6.4k, system prompt 3.6k. |
