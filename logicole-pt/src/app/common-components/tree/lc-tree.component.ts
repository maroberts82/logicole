import {AfterContentInit, Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcNodeTree, LcTreeData} from '@lc-app-models';
import {Observable, Subject} from 'rxjs';
import {DmlesSimpleTreeService} from './dmles-simple-tree.service';
import {LoggerService} from '@lc-logger-service';
import {IActionMapping, ITreeOptions, KEYS, TREE_ACTIONS, TreeComponent, TreeNode} from '@circlon/angular-tree-component';
import {StorageService} from '../../services/storage.service';
import {ILcTreeState} from './i-lc-tree-state';
import {takeUntil, tap} from 'rxjs/operators';
import {TreeDragData} from './tree-drag-data.model';

@Component({
  selector: 'lc-tree',
  templateUrl: './lc-tree.component.html'
})
export class LcTreeComponent<T extends LcTreeData> implements OnInit, AfterContentInit, OnDestroy {

  public actionMapping: IActionMapping = {
    mouse: {
      contextMenu: (tree, node, $event) => {
        $event.preventDefault();
      },
      dblClick: (tree, node, $event) => {
        if (node.data.hasChildIds) {
          TREE_ACTIONS.TOGGLE_EXPANDED(tree, node, $event);
        }
      },
      click: (tree, node, $event) => {
        if (!this.showCheckbox) {
          $event.shiftKey
            ? TREE_ACTIONS.TOGGLE_ACTIVE_MULTI(tree, node, $event)
            : TREE_ACTIONS.TOGGLE_ACTIVE(tree, node, $event);
          this.simpleTreeService.setClicked(node.data);
        }
      },
      expanderClick: (tree, node, $event) => {
        if (node.hasChildren) {
          TREE_ACTIONS.TOGGLE_EXPANDED(tree, node, $event);
          node.data.expanded = node.isExpanded;
          this.expand(node.data);
        }
      },
      checkboxClick: (tree, node, $event) => {
        node.data.checked = !node.data.checked;
        this.setCheckedNodes(node.id, node.data.checked, node.data);
      },
      drop: (tree, node, $event, {from, to}) => {
        const parentId = to.parent.id;
        this.dropNode(from, parentId, to.index);
      }
    },
    keys: {
      [KEYS.RIGHT]: TREE_ACTIONS.DRILL_DOWN,
      [KEYS.LEFT]: TREE_ACTIONS.DRILL_UP,
      [KEYS.DOWN]: TREE_ACTIONS.NEXT_NODE,
      [KEYS.UP]: TREE_ACTIONS.PREVIOUS_NODE,
      [KEYS.SPACE]: TREE_ACTIONS.TOGGLE_ACTIVE,
      [KEYS.ENTER]: TREE_ACTIONS.TOGGLE_ACTIVE
    }
  };


  @ViewChild('treeRoot', { static: true })
  public treeRoot: TreeComponent;


  private destroy$: Subject<boolean> = new Subject<boolean>();
  private selectedIds: Array<string> = new Array<string>();
  public dataLoaded$: Observable<LcNodeTree<T>> = new EventEmitter();

  @Output() public refreshClicked = new EventEmitter();
  @Output() public reSyncClicked = new EventEmitter();
  @Output() public childrenReSyncClicked = new EventEmitter();
  @Output() public createClicked = new EventEmitter();
  @Output() public removeClicked = new EventEmitter();
  @Output() public cancelClicked = new EventEmitter();
  @Output() public itemDropped = new EventEmitter();

  public state: ILcTreeState;
  @Input() public treeData: LcNodeTree<T>;
  @Input() public isLoading: boolean;
  @Input() public treeFilter: string;
  @Input() public viewOnly: boolean = true;
  @Input() public showCreate: boolean = false;
  @Input() public showRemove: boolean = false;
  @Input() public showReSync: boolean = false;
  @Input() public showReSyncChildren: boolean = false;
  @Input() public showRefreshCache: boolean = false;
  @Input() public showRefresh: boolean = true;

  @Input() public showCheckbox: boolean;
  @Input() public preSelectionIds: string[];
  @Input() public onItemSelection: any;
  @Input() public onRefresh: any;
  @Input() public isOpen: boolean;
  @Input() public nodeTitle: string;
  @Input() public nodeFoundId: string;
  @Input() public showExpandCollapse: boolean;
  @Input() public isCreateButtonDisabled: boolean;
  @Input() public isRemoveButtonDisabled: boolean;
  @Input() public isDraggable: boolean = false;
  @Input() public allowDragAndDrop: boolean;

  public showDragNode: boolean = this.isDraggable;



  public options: ITreeOptions = {
    actionMapping: this.actionMapping,
    hasChildrenField: 'hasChildIds',
    allowDragoverStyling: true,
    levelPadding: 10,
    useVirtualScroll: true,
    nodeHeight: 22,
    getChildren: this.getChildren.bind(this),
    nodeClass: node => ('lc-tree-style'),
    allowDrag: (node) => {
      return this.allowDragAndDrop;
    },
    allowDrop: (node) => {
      return this.allowDragAndDrop;
    },
    getNodeClone: (node) => ({
      ...node.data,
      name: `copy of ${node.data.name}`,
    }),
  };

  public draggedNode: LcNodeTree<T> = null;


  private selectedNodeData: LcNodeTree<T> = null;
  constructor(public simpleTreeService: DmlesSimpleTreeService<T>, private logger: LoggerService,
              private storageService: StorageService) {
  }

  public ngOnInit() {
    this.selectedIds = [];
    // We're overriding the built-in checkbox functionality and are using our own
    /*this.options.useCheckbox = this.showCheckbox;*/
    this.options.useCheckbox = false;
    if (this.viewOnly) {
      this.showRefresh = true;
      this.showReSync = false;
      this.showRefreshCache = false;
      this.showCreate = false;
      this.showRemove = false;
    }
    this.dataLoaded$ = this.simpleTreeService.dataLoaded
      .pipe(
        tap((data: LcNodeTree<T>) => {
          this.treeData = { ...this.treeData, ...data };
          this.selectedNodeData = this.simpleTreeService.getSelectedNode();
          if (this.selectedNodeData) {
            const ancestryArray = this.selectedNodeData.ancestry.split(',').filter(item => !!item);
            if (ancestryArray.length === 1 || this.nodeFoundId) {
              if (this.selectedNodeData.childIds.length > 0) {
                // Only expand nodes that have children
                this.setExpandedCollapsedNodes(ancestryArray, true);
              } else {
                // Filter out nodes that do not have children
                this.setExpandedCollapsedNodes(ancestryArray.filter(item => item !== this.selectedNodeData.id), true);
              }
            }
          }
          if (!this.showCheckbox) {
            const nodeIds: string[] = [];
            nodeIds.push(this.simpleTreeService.getCurrentNodeId());
            this.setActiveNodes(nodeIds, true);
          }
        })
      );

    this.simpleTreeService.updateTree
      .pipe(takeUntil(this.destroy$))
      .subscribe((data) => {
        if (this.selectedNodeData) {
          this.treeRoot.treeModel.update();
        }
      });
  }

  public ngAfterContentInit() {
    if (this.showCheckbox) {
      if (this.preSelectionIds) {
        this.applyPreSelections();
      } else if (this.simpleTreeService.selectedIds != null && this.simpleTreeService.selectedIds.length > 0) {
        this.setSelectedLeafNodes(this.simpleTreeService.selectedIds, true);
        this.setActiveNodes(this.simpleTreeService.selectedIds, true);
      }
    }
  }

  private applyPreSelections(){
    this.simpleTreeService.selectedIds = [];
    this.setSelectedLeafNodes(this.preSelectionIds, true);
    this.setActiveNodes(this.preSelectionIds, true);

    this.preSelectionIds.forEach(id => {
      this.simpleTreeService.selectedIds.push(id);
    });
  }

  public isChecked(node): boolean {
    if (node.data != null && this.simpleTreeService.selectedIds != null) {
      if (this.simpleTreeService.selectedIds.indexOf(node.data.id) > -1) {
        return true;
      } else {
        return false;
      }
    } else {
      return false;
    }
  }

  public showSelectedTreeList(node) {
    node.data.checked = !node.data.checked;
    this.setCheckedNodes(node.id, node.data.checked, node.data);
  }

  public expand(treeNode: LcNodeTree<T>) {
    return this.simpleTreeService.setExpanded(treeNode);
  }

  public expandAll() {
    setTimeout(() => {
      this.treeRoot.treeModel.expandAll();
    }, );

  }

  public collapseAll() {
    setTimeout(() => {
      this.treeRoot.treeModel.collapseAll();
    }, );


  }

  private setActiveNodes(nodeIds: Array<string>, active: boolean) {
    const activeNodeIds = {};
    nodeIds.forEach((id) => {
      activeNodeIds[id] = active;
    });
    this.state = {
      ...this.state, checkedNodeIds: activeNodeIds
    };

  }

  private setSelectedLeafNodes(nodeIds: Array<string>, selected: boolean) {
    const leafNodeIds = {};
    nodeIds.forEach((id) => {
      leafNodeIds[id] = selected;
    });
    this.state = {
      ...this.state, checkedNodeIds: leafNodeIds
    };

  }

  public getActiveNodes() {
    return this.state.checkedNodeIds;
  }

  protected setSelectedNodeIds() {
    this.simpleTreeService.selectedIds = Object.entries(this.state.checkedNodeIds)
      .filter(([key, value]) => {
        return (value === true);
      }).map((node) => node[0]);
  }

  private setExpandedCollapsedNodes(nodeIds: Array<string>, expanded: boolean) {
    const expandedNodeIds = {};
    nodeIds
      .forEach((id) => {
        expandedNodeIds[id] = expanded;
      });
    this.state = {
      ...this.state
    };
  }

  public doRefresh(cache: boolean = false) {
    this.treeRoot.treeModel.filterNodes(null, true);
    this.refreshClicked.emit(cache);
  }

  public doReSync() {
    this.reSyncClicked.emit();
  }

  public doChildrenReSync() {
    this.childrenReSyncClicked.emit();
  }

  public doCreate() {
     this.createClicked.emit();
  }

  public doRemove() {
    this.removeClicked.emit();
  }

  public doSelect() {
    this.setSelectedNodeIds();
    this.simpleTreeService.itemsSelected.emit(this.simpleTreeService.getSelectedIds());
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
    this.storageService.removeData('treeState');
  }

  get treeState() {
    return this.storageService.getData('treeState');
  }
  set treeState(state) {
    this.storageService.storeData('treeState', state, true);
  }


  private setCheckedNodes(id: string, checked: boolean, data: LcNodeTree<T>) {
    if (!this.simpleTreeService.selectedIds) {
      this.simpleTreeService.selectedIds = new Array<string>();
    }

    let foundAtIndex: number = null;
    for (let i = 0; i < this.simpleTreeService.selectedIds.length; i++) {
      if (this.simpleTreeService.selectedIds[i] === id) {
        foundAtIndex = i;
      }
    }

    if (foundAtIndex != null) {
      this.simpleTreeService.selectedIds.splice(foundAtIndex, 1);
      data.checked = false;
    } else {
      if (checked) {
        this.simpleTreeService.selectedIds.push(id);
      } else {
        this.simpleTreeService.selectedIds.splice(foundAtIndex, 1);
      }
      data.checked = checked;
    }

    this.setActiveNodes(this.simpleTreeService.selectedIds, true);
    this.simpleTreeService.setChecked(data);
  }


  public getChildren(node: TreeNode): any {
    this.isLoading = false;
    return this.simpleTreeService.onGetChildrenCB(node).toPromise();
  }


  public onDragStart($event) {
    this.draggedNode = $event.data;
  }

  public onDragEnd(node) {
    this.draggedNode = null;
  }

  private dropNode(child: T, parentId: string, index: number) {
    const newItem: TreeDragData<T> = new TreeDragData(this.draggedNode.data, parentId, index);
    this.simpleTreeService.onDropItem.emit(newItem);
  }
}
