import {EventEmitter, Injectable} from '@angular/core';
import {LcNodeTree, LcTreeData} from '@lc-app-models';
import {Observable} from 'rxjs';
import {TreeNode} from '@circlon/angular-tree-component';
import {TreeDragData} from './tree-drag-data.model';


export type TreeNodeCallback<T extends LcTreeData> = (id: string) => Observable<LcNodeTree<T>>;

export type TreeNodeExpandedCallback<T extends LcTreeData> = (row: LcNodeTree<T>) => void;
export type TreeNodeSelectedCallback<T extends LcTreeData> = (row: LcNodeTree<T>) => Observable<LcNodeTree<T>[]>;
export type TreeNodeGetChildrenCallback<T extends LcTreeData> = (node: TreeNode) => Observable<LcNodeTree<T>[]>;


@Injectable()
export class DmlesSimpleTreeService<T extends LcTreeData>{

  private _treeData: Array<LcNodeTree<T>> = [];

  public get treeData(): Array<LcNodeTree<T>> {
    return this._treeData;
  }

  public set treeData(treeData: Array<LcNodeTree<T>>) {
    this._treeData = treeData;
  }


  public nodeClicked: EventEmitter<LcNodeTree<T>> = new EventEmitter();
  public nodeChecked: EventEmitter<LcNodeTree<T>> = new EventEmitter();
  public dataLoaded: EventEmitter<LcNodeTree<T>> = new EventEmitter();
  public updateTree: EventEmitter<boolean> = new EventEmitter();
  public itemsSelected: EventEmitter<Array<string>> = new EventEmitter();
  public onDropItem: EventEmitter<TreeDragData<T>> = new EventEmitter();


  public childrenCB: TreeNodeCallback<T>;
  public onExpandedCB: TreeNodeExpandedCallback<T>;
  public onSelectedCB: TreeNodeSelectedCallback<T>;
  public onGetChildrenCB: TreeNodeGetChildrenCallback<T>;



  private _nodeSelected: LcNodeTree<T>;
  public viewOnly: boolean;
  public showCreate: boolean;
  public showRemove: boolean;
  public showReSync: boolean;
  public showRefreshCache: boolean;
  public showRefresh: boolean;
  public showReSyncChildren: boolean;
  public treeFilter: string;
  public selectedNodeTree: LcNodeTree<T>;
  public selectedNodeId: string;
  public selectedNodes: Array<string>;
  public selectedIds: string[] = [];

  public showSelectButton: boolean;

  public get nodeSelected() {
    return this._nodeSelected;
  }

  constructor() {
    this.nodeClicked = new EventEmitter();
    this.selectedNodes = [];

  }

  public setExpanded(row: LcNodeTree<T>) {
    this.onExpandedCB(row);
  }

  public setClicked(row: LcNodeTree<T>) {
      this.nodeClicked.emit(row);

  }

  public setChecked(row: LcNodeTree<T>) {
      this.nodeChecked.emit(row);
  }

  public setDataLoaded(data: any) {
    this.dataLoaded.emit(data);
    if (this.nodeSelected) {
      this.nodeSelected.selected = true;
    }
  }

  public setCurrentNodeTree(nodeTree: LcNodeTree<T>) {
    this.selectedNodeTree = nodeTree;
    if (this.selectedNodeTree && this.selectedNodeTree.data) {
      this.selectedNodeId = this.selectedNodeTree.data.id;
    }
  }

  public setCurrentNodeId(nodeId: string) {
    this.selectedNodeId = nodeId;
  }

  public getCurrentNodeId(): string {
    return this.selectedNodeId;
  }

  public getSelectedNode(): LcNodeTree<T> {
    return this.selectedNodeTree;
  }

  public getSelectedIds(): Array<string> {
    return this.selectedIds;
  }

  public removeSelectedId(idRemove: string) {
    for (let i = 0; i < this.selectedIds.length; i++) {
      const id: string = this.selectedIds[i];
      if (id === idRemove) {
        this.selectedIds.splice(i, 1);
        break;
      }
    }
  }

  public addTreeData(data: LcNodeTree<T>, onInit: boolean) {
    this.treeData = [];
    if (onInit) {
      this.setAllEmptyChildrenNull(data);
    }
    this.treeData.push(data);
  }

  public getChildren(node: TreeNode) {
    return this.onGetChildrenCB(node);
  }


  private setEmptyChildrenToNull(treeData: LcNodeTree<T>) {
    if (treeData &&
      treeData.data &&
      treeData.data.childIds &&
      treeData.data.childIds.length > 0 &&
      treeData.children &&
      treeData.children.length === 0) {
      treeData.children = null;
    }
  }


  private setAllEmptyChildrenNull(treeData: LcNodeTree<T>) {
     if (treeData && treeData.children) {
       if (treeData.data &&
         treeData.data.childIds &&
         treeData.data.childIds.length > 0 &&
         treeData.children &&
         treeData.children.length === 0) {
         treeData.children = null;
       } else {
         treeData.children.forEach(node => {
           this.setEmptyChildrenToNull(node);
           this.setAllEmptyChildrenNull(node);
         });
       }
     }
  }

}

