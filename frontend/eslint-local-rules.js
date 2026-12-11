// Custom ESLint rules for this project.
// Loaded as a local plugin from eslint.config.js under the `local-rules/` namespace.
//
// NOTE: In .vue files, vue-eslint-parser stores the template in a separate
// `templateBody` AST that ordinary rule selectors do NOT traverse. Template
// selectors (VAttribute, ...) only run when registered through
// `parserServices.defineTemplateBodyVisitor`. We therefore split rules that
// touch templates into a template visitor and a script visitor, and fall back
// to script-only where there is no template (plain .ts/.js files).

/** @type {import('eslint').ESLint.Plugin['rules']} */
const localRules = {
  // Pinia guardrail: mapWritableState makes store state writable from components.
  // Drop this rule if the target project does not use Pinia.
  'avoid-map-writable-state': {
    meta: {
      docs: { description: 'disallow mapWritableState', recommended: false },
      schema: [],
    },
    create(context) {
      return {
        CallExpression(node) {
          const callee = node.callee;
          if (callee.type === 'Identifier' && callee.name === 'mapWritableState') {
            context.report({ node: callee, message: 'Avoid using mapWritableState.' });
          }
        },
      };
    },
  },

  // Security: target="_blank" / window.open(..., '_blank') without noopener
  // lets the opened page access window.opener (reverse-tabnabbing).
  'no-blank-target-unsafe': {
    meta: {
      docs: { description: 'disallow unsafe _blank targets without noopener' },
      schema: [],
    },
    create(context) {
      const parserServices =
        (context.sourceCode && context.sourceCode.parserServices) || context.parserServices;

      const templateVisitor = {
        'VAttribute[directive=false][key.name="target"][value.value="_blank"]'(node) {
          const element = node.parent;
          const relAttr = element.attributes.find((attr) => attr.key.name === 'rel');
          if (!relAttr || (relAttr.value && !relAttr.value.value.includes('noopener'))) {
            context.report({
              node,
              message: 'Using target="_blank" without rel="noopener" is a security risk.',
            });
          }
        },
      };

      const scriptVisitor = {
        'CallExpression[callee.object.name="window"][callee.property.name="open"]'(node) {
          if (node.arguments.length >= 2 && node.arguments[1].value === '_blank') {
            const thirdArg = node.arguments[2];
            if (!thirdArg || (thirdArg.type === 'Literal' && !thirdArg.value.includes('noopener'))) {
              context.report({
                node,
                message: 'Using window.open() with "_blank" without "noopener" is a security risk.',
              });
            }
          }
        },
      };

      return parserServices && parserServices.defineTemplateBodyVisitor
        ? parserServices.defineTemplateBodyVisitor(templateVisitor, scriptVisitor)
        : scriptVisitor;
    },
  },
};

export default localRules;
