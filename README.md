# 📝 Minimal Task Manager — Checkpoint 02

## 📌 Descripción del proyecto

Este proyecto consiste en una aplicación Android de gestión de tareas desarrollada de forma incremental a lo largo de varios laboratorios.  
El objetivo del **Checkpoint 02** es **modernizar la interfaz de usuario y los patrones de interacción** aplicando **Material Design 3**, manteniendo la arquitectura **MVVM + Repository** implementada en checkpoints anteriores.

En este checkpoint **no se introducen nuevas capas arquitectónicas**. El trabajo se centra exclusivamente en presentación, experiencia de usuario y consistencia visual.

---

## 🎯 Objetivos del Checkpoint-02

Durante este checkpoint se han cumplido los siguientes objetivos:

- Aplicar **Material Design 3** de forma global  
- Definir un **esquema de colores y tipografías** consistente  
- Sustituir componentes legacy por **Material Components**  
- Mejorar la estructura visual y la interacción con las tareas  
- Introducir un **Floating Action Button (FAB)** como acción principal  
- Implementar el detalle y la edición de tareas mediante un **Modal Bottom Sheet**  
- Mejorar la entrada de fechas usando **Material Date Picker**  
- Añadir **internacionalización básica** (idioma por defecto + inglés)  
- Mantener una arquitectura limpia basada en **MVVM**

---

## 🧱 Arquitectura

La aplicación sigue una arquitectura **Model–View–ViewModel (MVVM)** con un patrón **Repository**.

### Capas principales

- **Dominio**
  - `Task`: modelo de negocio que representa una tarea

- **Datos**
  - `local`: base de datos Room (Entity, DAO)
  - `remote`: servicio Retrofit para la API
  - `mapper`: conversión entre Entity, DTO y modelo de dominio
  - `repository`: punto único de acceso a los datos

- **Presentación**
  - Navegación basada en Fragments mediante el **Navigation Component**
  - Los ViewModels exponen datos observables a la UI
  - La UI interactúa únicamente con el ViewModel

### Flujo de datos
UI (Fragments) -> ViewModel -> Repository ->
Room (Local) y Retrofit (Remoto)

La **base de datos local (Room) se considera la fuente de verdad**.  
La sincronización con la API es tolerante a fallos y no compromete la persistencia local.

---

## 🎨 Material Design 3 y mejoras de UI

### Tematización

- Tema global basado en **Material Design 3**
- Esquema de colores definido en `colors.xml`
- Tipografías centralizadas en el tema
- Eliminación de colores y tamaños hardcodeados en layouts

### Migración de componentes

Se han sustituido componentes legacy por equivalentes Material:

| Componente legacy | Componente Material |
|------------------|--------------------|
| Button | MaterialButton |
| EditText | TextInputLayout + TextInputEditText |
| CheckBox | MaterialCheckBox |
| Ítems de lista | MaterialCardView |

---

## 📋 Lista de tareas y acción principal

- Las tareas se muestran usando **MaterialCardView**, mejorando la separación visual y la sensación de elemento interactivo
- Se añade un **Floating Action Button (FAB)** como acción principal para crear tareas
- La acción de “Añadir” se elimina de la app bar siguiendo las guías de Material

---

## 🧩 Detalle y edición de tareas (Modal Bottom Sheet)

El detalle y la edición de tareas se realizan mediante un **Modal Bottom Sheet**, proporcionando una interacción moderna y no intrusiva.

### Comportamiento

- El Bottom Sheet se abre en **modo visualización**
- Muestra título, descripción, fecha límite, categoría y estado
- Incluye una **MaterialToolbar** con acciones contextuales:
  - **Editar** en modo vista
  - **Guardar** en modo edición
- Al editar, los campos de solo lectura se sustituyen por campos editables
- Al guardar, los cambios se persisten a través del ViewModel y el Repository

El Bottom Sheet **no accede directamente a Room ni a la API**, respetando la separación de responsabilidades.

---

## 📅 Mejora en la entrada de fechas

- La entrada manual de fechas se ha sustituido por **MaterialDatePicker**
- Reduce errores de formato
- Mejora la experiencia de usuario y la accesibilidad

---

## 🌍 Internacionalización

- Todos los textos visibles se obtienen desde recursos (`strings.xml`)
- Traducción al inglés incluida en `values-en/strings.xml`
- La aplicación se adapta correctamente al cambiar el idioma del dispositivo

---

## 💾 Persistencia y sincronización

- Room actúa como **fuente de verdad**
- Los cambios en las tareas se persisten localmente
- La sincronización con la API se realiza de forma segura:
  - Errores remotos (por ejemplo HTTP 500) no rompen la aplicación
  - Los datos locales se mantienen tras cerrar y reabrir la app

Este enfoque garantiza **robustez y tolerancia a fallos**.

---

## ▶️ Vídeo de demostración

📹 **Enlace al vídeo:**  
*(https://drive.google.com/file/d/1LYDF4wIJnkChpsR1ZUbFs18E9SDrdlBJ/view)*

---

## 🔗 Repositorio

📦 **Repositorio en GitHub:**  
*(https://github.com/ESEI-Dispositivos-moviles/mobile-task-manager-Ju4anchi)*

---


