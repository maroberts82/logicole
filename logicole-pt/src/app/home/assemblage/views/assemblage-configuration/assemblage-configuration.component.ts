import {Component, Input, OnInit} from '@angular/core';
import {Assemblage} from '../../models/assemblage.model';

@Component({
  selector: 'lc-assemblage-configuration',
  templateUrl: './assemblage-configuration.component.html'
})
export class AssemblageConfigurationComponent implements OnInit {

  @Input() public assemblage: Assemblage;

  constructor() { }

  public ngOnInit(): void { }
}
