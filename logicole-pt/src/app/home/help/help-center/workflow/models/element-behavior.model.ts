import {BpmnBehaviorData} from './bpmn-behavior-data.model';
import {IBpmnElement} from './i-bpmn-element';
import {ElementStateData} from './element-state-data.model';

export class ElementBehavior {

  public static clickFocusBehavior: ElementBehavior = null;
  public static hoverFocusBehavior: ElementBehavior = null;

  public name: string;
  public availableStates: ElementStateData[] = [];

  constructor(name: string, bpmnElem?: IBpmnElement) {
    this.name = name;

    if (bpmnElem) {
      const data = bpmnElem.diagram.bpmnBehaviorData.bpmnElemData[bpmnElem.id];
      if (data && data.states) {
        for (let i = 0; i < data.states.length; i++) {
          this.addAvailableState(bpmnElem.createElementStateData(data.states[i]));
        }
      }
    }

  }

  public static getDiagramDefaultInstance(bpmnElem: IBpmnElement) {
    const name = bpmnElem.diagram.bpmnBehaviorData.dfltElemBehavior;
    if ((name === 'clickFocus') || (name === 'default')) {
      return ElementBehavior.getClickFocusBehavior(bpmnElem);
    } else if (name === 'hoverFocus') {
      return ElementBehavior.getHoverFocusBehavior(bpmnElem);
    }
    return null;
  }

  public static getInstance(name: string, bpmnElem: IBpmnElement) {
    if (!name || (name === 'default')) {
      const dflt = ElementBehavior.getDiagramDefaultInstance(bpmnElem);
      if (dflt) {
        return dflt;
      }
    }
    if (name === 'clickFocus') {
      return ElementBehavior.getClickFocusBehavior(bpmnElem);
    } else if (name === 'hoverFocus') {
      return ElementBehavior.getHoverFocusBehavior(bpmnElem);
    } else if (name === 'custom') {
      return new ElementBehavior(name, bpmnElem);
    }
    bpmnElem.diagram.logger.warn('Unrecognized ElementBehavior type: ' + name);
    return ElementBehavior.getClickFocusBehavior(bpmnElem);
  }

  public static getClickFocusBehavior(bpmnElem: IBpmnElement) {
    if (!ElementBehavior.clickFocusBehavior) {
      ElementBehavior.clickFocusBehavior = new ElementBehavior('clickFocus', bpmnElem);

      let state = bpmnElem.createElementStateData({style: 'stdSelected', appliesTo: '0110', showDfltOverlay: true});
      ElementBehavior.clickFocusBehavior.addAvailableState(state);

      state = bpmnElem.createElementStateData({style: 'hasDataHover', appliesTo: '1000'});
      ElementBehavior.clickFocusBehavior.addAvailableState(state);

      state = bpmnElem.createElementStateData({style: 'hasData', appliesTo: '0001'});
      ElementBehavior.clickFocusBehavior.addAvailableState(state);
    }
    return ElementBehavior.clickFocusBehavior;
  }

  public static getHoverFocusBehavior(bpmnElem: IBpmnElement) {
    if (!ElementBehavior.hoverFocusBehavior) {
      ElementBehavior.hoverFocusBehavior = new ElementBehavior('clickFocus', bpmnElem);

      let state = bpmnElem.createElementStateData({style: 'stdSelected', appliesTo: '1100', showDfltOverlay: true});
      ElementBehavior.hoverFocusBehavior.addAvailableState(state);

      state = bpmnElem.createElementStateData({style: 'hasDataHover', appliesTo: '0000'});
      ElementBehavior.hoverFocusBehavior.addAvailableState(state);

      state = bpmnElem.createElementStateData({style: 'hasData', appliesTo: '0011'});
      ElementBehavior.hoverFocusBehavior.addAvailableState(state);
    }
    return ElementBehavior.hoverFocusBehavior;
  }

  private getApplicableState(hover, selected): ElementStateData {
    const stateKey = BpmnBehaviorData.getAppliesToKey(hover, selected);
    let state = null;

    for (let i = 0; i < this.availableStates.length; i++) {
      if (this.availableStates[i].appliesToState(stateKey)) {
        state = this.availableStates[i];
      }
    }
    return state;
  }

  public applyState(bpmnElem: IBpmnElement) {
    this.applyStateSimple(bpmnElem);
  }

  private applyStateSimple(bpmnElem: IBpmnElement) {
    const nextState = this.getApplicableState(bpmnElem.hover, bpmnElem.selected);
    if (bpmnElem.currentState && (bpmnElem.currentState === nextState)) {
      // No change
      // TODO Revisit - had to add this back. Was fixed;
      bpmnElem.reapplyCurrentState();
      return bpmnElem.currentState;
    } else {
      if (bpmnElem.currentState) {
        bpmnElem.removeOverlay(bpmnElem.currentState);
      }
      bpmnElem.currentState = nextState;
      if (bpmnElem.currentState) {
        bpmnElem.setElementState(bpmnElem.currentState);
      } else {
        // Added this so that thumbnail restoreDefaultState will re-render.
        bpmnElem.fireUpdateEvent();
      }
    }
  }

  public addAvailableState(elemStateData: ElementStateData) {
    this.availableStates.push(elemStateData);
  }

  public addNewState(bpmnElem: IBpmnElement): ElementStateData {
    const nm = 'State ' + (this.availableStates.length + 1);
    const newState = bpmnElem.createElementStateData({name: nm});

    this.availableStates.push(newState);
    return newState;
  }

  public removeState(bpmnElem: IBpmnElement, elemStateData: ElementStateData) {
    if (elemStateData) {
      bpmnElem.removeOverlay(elemStateData);
    }
    let found = false;
    for (let i = 0; i < this.availableStates.length; i++) {
      if (this.availableStates[i] === elemStateData) {
        this.availableStates.splice(i, 1);
        found = true;
        break;
      }
    }

    if (!found) {
      bpmnElem.logger.warn('Failed to find elemSateData to remove.');
    }
  }

}
