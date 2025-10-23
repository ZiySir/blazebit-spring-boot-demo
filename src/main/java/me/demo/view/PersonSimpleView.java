/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Blazebit
 */

package me.demo.view;

import com.blazebit.persistence.view.*;
import me.demo.model.*;

@EntityView(Person.class)
public interface PersonSimpleView {
    
    @IdMapping
    Long getId();

    String getName();

}
