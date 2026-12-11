import { createPinia } from 'pinia';
import { createApp } from 'vue';

import App from './App.vue';
import vuetify from './plugins/vuetify.js';
import router from './router/index.js';
import './styles/main.css';
import './styles/portal.css';
import './styles/vuetify-overrides.css'

const app = createApp(App);

app.use(createPinia());
app.use(router);
app.use(vuetify);
app.mount('#app');
