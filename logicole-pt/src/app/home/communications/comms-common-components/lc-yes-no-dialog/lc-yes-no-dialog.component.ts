import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';

@Component({
    selector: 'lc-yes-no-dialog',
    templateUrl: './lc-yes-no-dialog.component.html',
    styleUrls: ['./lc-yes-no-dialog.component.scss']
})
export class LcYesNoDialogComponent implements OnInit {
    @Input() public title: string;
    @Input() public message: string;

    @Output() public yesClicked: EventEmitter<string> = new EventEmitter();
    @Output() public noClicked: EventEmitter<string> = new EventEmitter();

    constructor() { }

    public ngOnInit() {
    }

    public onYesClicked(): void {
        this.yesClicked.emit('yes');
    }

    public onNoClicked(): void {
        this.noClicked.emit('no');
    }
}
