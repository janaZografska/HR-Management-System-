<template>
  <PageShell
    eyebrow="Administration"
    title="Document templates"
    description="Reusable text for employee agreements."
    :contained="false"
    ><template #actions
      ><v-btn color="primary" @click="open()">New template</v-btn></template
    ><v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert>
    <section class="portal-card">
      <p class="portal-muted mb-5">
        Available placeholders: <code v-pre>{{ employeeName }}</code
        >, <code v-pre>{{ salary }}</code
        >, <code v-pre>{{ currency }}</code
        >, <code v-pre>{{ startDate }}</code
        >.
      </p>
      <p v-if="!templates.length" class="portal-empty">
        Create a template to reuse agreement wording.
      </p>
      <div v-for="t in templates" :key="t.id" class="portal-list-row">
        <strong>{{ t.name }}</strong>
        <div class="portal-actions">
          <v-btn variant="text" @click="open(t)">Edit</v-btn
          ><v-btn variant="text" color="error" @click="removeTarget = t"
            >Delete</v-btn
          >
        </div>
      </div>
    </section>
    <v-dialog v-model="dialog" max-width="760" :persistent="saving"
      ><v-card rounded="xl"
        ><v-card-title class="pa-6">{{
          editing ? "Edit template" : "New template"
        }}</v-card-title
        ><v-card-text
          ><v-text-field
            v-model="name"
            label="Template name"
            variant="outlined"
            maxlength="200"
          /><v-textarea
            v-model="content"
            label="Template text"
            variant="outlined"
            rows="12"
            maxlength="50000"
            counter
          /><v-alert v-if="dialogError" type="error" variant="tonal">{{
            dialogError
          }}</v-alert></v-card-text
        ><v-card-actions
          ><v-spacer /><v-btn :disabled="saving" @click="dialog = false"
            >Cancel</v-btn
          ><v-btn
            color="primary"
            :loading="saving"
            :disabled="!name.trim() || !content.trim()"
            @click="save"
            >Save template</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    ><v-dialog
      :model-value="!!removeTarget"
      max-width="440"
      @update:model-value="!$event && (removeTarget = null)"
      ><v-card
        title="Delete this template?"
        text="Existing agreements keep their saved text."
        ><v-card-actions
          ><v-spacer /><v-btn @click="removeTarget = null">Keep template</v-btn
          ><v-btn color="error" @click="remove">Delete</v-btn></v-card-actions
        ></v-card
      ></v-dialog
    ></PageShell
  >
</template>
<script setup lang="ts">
import { onMounted, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
interface Template {
  id: string;
  name: string;
  content: string;
}
const templates = ref<Template[]>([]),
  editing = ref<Template | null>(null),
  removeTarget = ref<Template | null>(null),
  dialog = ref(false),
  name = ref(""),
  content = ref(""),
  saving = ref(false),
  error = ref(""),
  dialogError = ref("");
async function load() {
  try {
    templates.value = (await api.get<Template[]>("/portal/templates")).data;
  } catch (e) {
    error.value = errorMessage(e);
  }
}
function open(t?: Template) {
  editing.value = t ?? null;
  name.value = t?.name ?? "";
  content.value = t?.content ?? "";
  dialogError.value = "";
  dialog.value = true;
}
async function save() {
  saving.value = true;
  try {
    const body = { name: name.value, content: content.value };
    if (editing.value)
      await api.put(`/portal/templates/${editing.value.id}`, body);
    else await api.post("/portal/templates", body);
    dialog.value = false;
    await load();
  } catch (e) {
    dialogError.value = errorMessage(e);
  } finally {
    saving.value = false;
  }
}
async function remove() {
  if (!removeTarget.value) return;
  try {
    await api.delete(`/portal/templates/${removeTarget.value.id}`);
    removeTarget.value = null;
    await load();
  } catch (e) {
    error.value = errorMessage(e);
  }
}
onMounted(load);
</script>
