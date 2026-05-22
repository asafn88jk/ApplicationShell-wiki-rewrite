export function buildConnectionsTree() {
  return {
    nodes: [],
    selectedNodeId: undefined,
  }
}

export function buildEditorDefinition() {
  return {
    id: 'connectionProfile.form:1',
    kind: 'form-details',
    model: {
      data: {},
      fields: [],
    },
  }
}
