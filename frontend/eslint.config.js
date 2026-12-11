import { globalIgnores } from 'eslint/config';
import pluginVue from 'eslint-plugin-vue';
import { withVueTs, vueTsConfigs } from '@vue/eslint-config-typescript';
import localRules from './eslint-local-rules.js';

export default withVueTs(
  {
    // Allow plain <script> / <script setup> while the migration to lang="ts" continues.
    scriptLangs: ['ts', 'js'],
  },
  {
    name: 'app/files-to-lint',
    files: ['**/*.{js,mjs,cjs,ts,mts,cts,vue}'],
  },
  globalIgnores(['dist/**', 'node_modules/**']),
  pluginVue.configs['flat/recommended'],
  vueTsConfigs.recommended,
  {
    name: 'app/rules',
    plugins: {
      'local-rules': {
        rules: localRules,
      },
    },
    rules: {
      // One attribute per line, always on its own line.
      'vue/max-attributes-per-line': ['warn', {
        singleline: { max: 1 },
        multiline: { max: 1 },
      }],
      'local-rules/no-blank-target-unsafe': 'error',
      'local-rules/avoid-map-writable-state': 'warn',
    },
  },
);
