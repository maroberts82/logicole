import {ViewParameters} from './view-parameters';
import {IViewPort} from './iview-port';

export interface ViewPortContent {
  registerViewPort(vp: IViewPort);

  setViewPortParams(params: ViewParameters);
}
