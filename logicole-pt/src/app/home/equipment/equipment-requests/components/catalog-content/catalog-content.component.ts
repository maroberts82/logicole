import {Component} from '@angular/core';
import {RequestService} from '../../services/request.service';

@Component({
  selector: 'lc-catalog-content',
  templateUrl: './catalog-content.component.html'
})
export class CatalogContentComponent {

  constructor(public requestService: RequestService) {
  }

}
