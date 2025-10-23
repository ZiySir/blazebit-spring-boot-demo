/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Blazebit
 */

package me.demo.view;

import com.blazebit.persistence.view.*;
import me.demo.model.*;

@EntityView(Cat.class)
public interface CatWithOwnerView extends CatSimpleView {
    
    PersonSimpleView getOwner();

}
